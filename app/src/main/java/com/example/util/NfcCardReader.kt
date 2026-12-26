package com.example.util

import android.app.Activity
import android.content.Context
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Handler
import android.os.Looper
import com.example.model.CardNetwork
import java.io.IOException
import java.nio.charset.StandardCharsets

data class NfcCardData(
    val cardNumber: String,
    val expiryDate: String,
    val holderName: String,
    val network: CardNetwork
)

sealed class NfcStatus {
    data object Ready : NfcStatus()
    data object Disabled : NfcStatus()
    data object Unsupported : NfcStatus()
}

sealed class NfcReadResult {
    data class Success(val data: NfcCardData) : NfcReadResult()
    data class Error(val message: String) : NfcReadResult()
}

/**
 * 100% offline EMV contactless card reader powered by native Android NfcAdapter + IsoDep.
 * Sends SELECT PPSE, SELECT AID, GET PROCESSING OPTIONS (with PDOL support), and READ RECORD
 * APDUs, then parses BER-TLV tags (57, 5A, 5F24, 5F20) without ever touching the network.
 */
object NfcCardReader {
    // PPSE: "2PAY.SYS.DDF01"
    private val SELECT_PPSE_APDU = byteArrayOf(
        0x00, 0xA4.toByte(), 0x04, 0x00, 0x0E,
        0x32, 0x50, 0x41, 0x59, 0x2E, 0x53, 0x59,
        0x53, 0x2E, 0x44, 0x44, 0x46, 0x30, 0x31,
        0x00
    )

    // Common payment network AIDs used as fallback if PPSE yields no candidates
    private val FALLBACK_AIDS = listOf(
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03, 0x10, 0x10), // Visa Credit/Debit
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x04, 0x10, 0x10), // Mastercard
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x05, 0x24, 0x10, 0x10), // RuPay
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x25, 0x01),       // Amex
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x01, 0x52, 0x30, 0x10), // Discover
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x65, 0x10, 0x10), // JCB
        byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x03, 0x33, 0x01, 0x01, 0x01) // UnionPay
    )

    fun checkNfcStatus(context: Context): NfcStatus {
        val adapter = try {
            NfcAdapter.getDefaultAdapter(context)
        } catch (_: Exception) {
            null
        } ?: return NfcStatus.Unsupported
        return if (adapter.isEnabled) NfcStatus.Ready else NfcStatus.Disabled
    }

    fun startReading(
        activity: Activity,
        onResult: (NfcReadResult) -> Unit
    ): NfcStatus {
        val status = checkNfcStatus(activity)
        if (status != NfcStatus.Ready) return status

        val adapter = NfcAdapter.getDefaultAdapter(activity) ?: return NfcStatus.Unsupported
        val flags = NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK

        try {
            adapter.enableReaderMode(
                activity,
                { tag: Tag? ->
                    if (tag == null) {
                        postResult(onResult, NfcReadResult.Error("No card detected. Hold it steady behind your phone."))
                        return@enableReaderMode
                    }
                    val result = readTag(tag)
                    postResult(onResult, result)
                },
                flags,
                null
            )
        } catch (_: Exception) {
            return NfcStatus.Unsupported
        }
        return NfcStatus.Ready
    }

    fun stopReading(activity: Activity) {
        try {
            NfcAdapter.getDefaultAdapter(activity)?.disableReaderMode(activity)
        } catch (_: Exception) {
            // Safe cleanup if activity is finishing or NFC unavailable
        }
    }

    private fun postResult(onResult: (NfcReadResult) -> Unit, result: NfcReadResult) {
        Handler(Looper.getMainLooper()).post { onResult(result) }
    }

    private fun readTag(tag: Tag): NfcReadResult {
        val isoDep = IsoDep.get(tag)
            ?: return NfcReadResult.Error("This card does not support contactless EMV reading.")

        return try {
            isoDep.timeout = 4000
            isoDep.connect()

            val tlvResponses = mutableListOf<ByteArray>()
            val candidateAids = mutableListOf<ByteArray>()

            // 1. SELECT PPSE (2PAY.SYS.DDF01)
            val ppseResp = transceiveWithRetry(isoDep, SELECT_PPSE_APDU)
            if (ppseResp != null && isStatusOk(ppseResp)) {
                val payload = stripStatusWord(ppseResp)
                tlvResponses.add(payload)
                val parsedAids = findAllTagValues(payload, "4F")
                for (aid in parsedAids) {
                    if (aid.isNotEmpty() && candidateAids.none { it.contentEquals(aid) }) {
                        candidateAids.add(aid)
                    }
                }
            }

            // Add fallback AIDs after any PPSE candidates
            for (fallback in FALLBACK_AIDS) {
                if (candidateAids.none { it.contentEquals(fallback) }) {
                    candidateAids.add(fallback)
                }
            }

            // 2. Try each candidate AID: SELECT AID -> GPO -> READ RECORD
            for (aid in candidateAids) {
                val selectAidApdu = buildSelectAidApdu(aid)
                val selectResp = transceiveWithRetry(isoDep, selectAidApdu) ?: continue
                if (!isStatusOk(selectResp)) continue

                val selectPayload = stripStatusWord(selectResp)
                tlvResponses.add(selectPayload)

                // Check if card details are already present
                parseEmvResponses(tlvResponses)?.let {
                    return NfcReadResult.Success(it)
                }

                // 3. GET PROCESSING OPTIONS (using PDOL from tag 9F38 if present)
                val pdol = findFirstTagValue(selectPayload, "9F38")
                val gpoApdu = buildGpoApdu(pdol)
                var gpoResp = transceiveWithRetry(isoDep, gpoApdu)
                if (gpoResp == null || !isStatusOk(gpoResp)) {
                    // Fallback simple GPO (empty PDOL)
                    gpoResp = transceiveWithRetry(isoDep, buildGpoApdu(null))
                }

                val aflEntries = mutableListOf<Triple<Int, Int, Int>>() // (sfi, firstRec, lastRec)
                if (gpoResp != null && isStatusOk(gpoResp)) {
                    val gpoPayload = stripStatusWord(gpoResp)
                    tlvResponses.add(gpoPayload)

                    // Check Response Message Template Format 1 (tag 80) or Format 2 (tag 77 / 94)
                    val aflBytes = findFirstTagValue(gpoPayload, "94")
                        ?: findFirstTagValue(gpoPayload, "80")?.let { fmt1 ->
                            if (fmt1.size > 2) fmt1.copyOfRange(2, fmt1.size) else null
                        }

                    if (aflBytes != null && aflBytes.size >= 4) {
                        var i = 0
                        while (i + 3 < aflBytes.size) {
                            val sfi = (aflBytes[i].toInt() and 0xFF) ushr 3
                            val firstRec = aflBytes[i + 1].toInt() and 0xFF
                            val lastRec = aflBytes[i + 2].toInt() and 0xFF
                            if (sfi in 1..30 && firstRec in 1..lastRec && lastRec <= 31) {
                                aflEntries.add(Triple(sfi, firstRec, lastRec))
                            }
                            i += 4
                        }
                    }
                }

                // 4. READ RECORD based on AFL (or probe common SFI 1..3, records 1..4 if AFL absent)
                if (aflEntries.isNotEmpty()) {
                    for ((sfi, firstRec, lastRec) in aflEntries) {
                        for (rec in firstRec..lastRec) {
                            val recResp = transceiveWithRetry(isoDep, buildReadRecordApdu(sfi, rec))
                            if (recResp != null && isStatusOk(recResp)) {
                                tlvResponses.add(stripStatusWord(recResp))
                            }
                        }
                    }
                } else {
                    for (sfi in 1..3) {
                        for (rec in 1..4) {
                            val recResp = transceiveWithRetry(isoDep, buildReadRecordApdu(sfi, rec))
                            if (recResp != null && isStatusOk(recResp)) {
                                tlvResponses.add(stripStatusWord(recResp))
                            }
                        }
                    }
                }

                parseEmvResponses(tlvResponses)?.let {
                    return NfcReadResult.Success(it)
                }
            }

            // Last attempt across all collected responses
            parseEmvResponses(tlvResponses)?.let {
                return NfcReadResult.Success(it)
            }

            NfcReadResult.Error("Couldn't read card details. Keep the card flat against the NFC area and try again.")
        } catch (_: IOException) {
            NfcReadResult.Error("Card moved away too quickly. Hold it steady behind your phone and retry.")
        } catch (_: SecurityException) {
            NfcReadResult.Error("NFC access was interrupted. Please try scanning again.")
        } catch (_: Exception) {
            NfcReadResult.Error("Unable to read this contactless card. You can enter its details manually.")
        } finally {
            try {
                isoDep.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun transceiveWithRetry(isoDep: IsoDep, apdu: ByteArray): ByteArray? {
        for (attempt in 0 until 2) {
            try {
                val resp = isoDep.transceive(apdu)
                if (resp != null && resp.size >= 2) {
                    // Handle SW1=6C (wrong Le length) automatically
                    val sw1 = resp[resp.size - 2].toInt() and 0xFF
                    val sw2 = resp[resp.size - 1].toInt() and 0xFF
                    if (sw1 == 0x6C && apdu.isNotEmpty()) {
                        val adjusted = apdu.copyOf()
                        adjusted[adjusted.size - 1] = sw2.toByte()
                        return isoDep.transceive(adjusted)
                    }
                    // Handle SW1=61 (more bytes available via GET RESPONSE)
                    if (sw1 == 0x61) {
                        val getResp = byteArrayOf(0x00, 0xC0.toByte(), 0x00, 0x00, sw2.toByte())
                        val more = isoDep.transceive(getResp)
                        if (more != null && more.size >= 2) {
                            return stripStatusWord(resp) + more
                        }
                    }
                    return resp
                }
            } catch (_: IOException) {
                if (attempt == 1) return null
            } catch (_: Exception) {
                return null
            }
        }
        return null
    }

    private fun isStatusOk(response: ByteArray): Boolean {
        if (response.size < 2) return false
        val sw1 = response[response.size - 2].toInt() and 0xFF
        val sw2 = response[response.size - 1].toInt() and 0xFF
        return sw1 == 0x90 && sw2 == 0x00
    }

    private fun stripStatusWord(response: ByteArray): ByteArray {
        return if (response.size >= 2) response.copyOfRange(0, response.size - 2) else ByteArray(0)
    }

    private fun buildSelectAidApdu(aid: ByteArray): ByteArray {
        return byteArrayOf(0x00, 0xA4.toByte(), 0x04, 0x00, aid.size.toByte()) + aid + byteArrayOf(0x00)
    }

    private fun buildReadRecordApdu(sfi: Int, recordNumber: Int): ByteArray {
        val p2 = ((sfi shl 3) or 0x04).toByte()
        return byteArrayOf(0x00, 0xB2.toByte(), recordNumber.toByte(), p2, 0x00)
    }

    private fun buildGpoApdu(pdol: ByteArray?): ByteArray {
        val pdolData = if (pdol != null && pdol.isNotEmpty()) buildPdolData(pdol) else ByteArray(0)
        val cmdData = byteArrayOf(0x83.toByte(), pdolData.size.toByte()) + pdolData
        return byteArrayOf(0x80.toByte(), 0xA8.toByte(), 0x00, 0x00, cmdData.size.toByte()) + cmdData + byteArrayOf(0x00)
    }

    private fun buildPdolData(pdol: ByteArray): ByteArray {
        val out = mutableListOf<Byte>()
        var i = 0
        while (i < pdol.size) {
            val tagFirst = pdol[i].toInt() and 0xFF
            val tagHex = if ((tagFirst and 0x1F) == 0x1F && i + 1 < pdol.size) {
                i += 2
                String.format("%02X%02X", tagFirst, pdol[i - 1].toInt() and 0xFF)
            } else {
                i += 1
                String.format("%02X", tagFirst)
            }
            if (i >= pdol.size) break
            val len = pdol[i].toInt() and 0xFF
            i += 1
            if (len <= 0 || len > 64) continue

            val defaultBytes = when (tagHex) {
                "9F66" -> byteArrayOf(0x36, 0x00, 0x40, 0x00) // TTQ: contactless EMV supported
                "9F02" -> byteArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x01) // Amount authorized
                "9F03" -> ByteArray(6) // Amount other
                "9F1A" -> byteArrayOf(0x03, 0x56) // Country code (0356)
                "95" -> ByteArray(5) // TVR
                "5F2A" -> byteArrayOf(0x03, 0x56) // Currency code
                "9A" -> byteArrayOf(0x26, 0x01, 0x01) // Transaction date
                "9C" -> byteArrayOf(0x00) // Purchase
                "9F37" -> byteArrayOf(0x12, 0x34, 0x56, 0x78) // Unpredictable number
                else -> ByteArray(len)
            }

            val value = if (defaultBytes.size == len) {
                defaultBytes
            } else if (defaultBytes.size > len) {
                defaultBytes.copyOfRange(0, len)
            } else {
                ByteArray(len - defaultBytes.size) + defaultBytes
            }
            value.forEach { out.add(it) }
        }
        return out.toByteArray()
    }

    /**
     * Parses EMV card fields (PAN, Expiry MM/YY, Cardholder Name, Network) from BER-TLV responses.
     * Supports Tag 57 (Track 2 Equivalent), Tag 5A (PAN), Tag 5F24 (Expiry), and Tag 5F20 (Name).
     */
    internal fun parseEmvResponses(responses: List<ByteArray>): NfcCardData? {
        var pan = ""
        var expiry = ""
        var holderName = ""

        for (bytes in responses) {
            // Tag 57: Track 2 Equivalent Data
            if (pan.isBlank() || expiry.isBlank()) {
                findFirstTagValue(bytes, "57")?.let { track2 ->
                    val hex = track2.toHexString()
                    val sepIdx = hex.indexOfFirst { it == 'D' || it == 'd' || it == '=' }
                    if (sepIdx > 0) {
                        val candidatePan = hex.substring(0, sepIdx).filter { it.isDigit() }
                        if (pan.isBlank() && candidatePan.length in 12..19) {
                            pan = candidatePan
                        }
                        if (expiry.isBlank() && sepIdx + 4 < hex.length) {
                            val yymm = hex.substring(sepIdx + 1, sepIdx + 5)
                            if (yymm.all { it.isDigit() }) {
                                val yy = yymm.substring(0, 2)
                                val mm = yymm.substring(2, 4)
                                val mmInt = mm.toIntOrNull()
                                if (mmInt != null && mmInt in 1..12) {
                                    expiry = "$mm/$yy"
                                }
                            }
                        }
                    }
                }
            }

            // Tag 5A: Application Primary Account Number (PAN)
            if (pan.isBlank()) {
                findFirstTagValue(bytes, "5A")?.let { rawPan ->
                    val candidate = rawPan.toHexString().trimEnd('F', 'f').filter { it.isDigit() }
                    if (candidate.length in 12..19) {
                        pan = candidate
                    }
                }
            }

            // Tag 5F24: Application Expiration Date (YYMMDD)
            if (expiry.isBlank()) {
                findFirstTagValue(bytes, "5F24")?.let { rawExp ->
                    val hex = rawExp.toHexString()
                    if (hex.length >= 4 && hex.substring(0, 4).all { it.isDigit() }) {
                        val yy = hex.substring(0, 2)
                        val mm = hex.substring(2, 4)
                        val mmInt = mm.toIntOrNull()
                        if (mmInt != null && mmInt in 1..12) {
                            expiry = "$mm/$yy"
                        }
                    }
                }
            }

            // Tag 5F20: Cardholder Name (ASCII, often LAST/FIRST)
            if (holderName.isBlank()) {
                findFirstTagValue(bytes, "5F20")?.let { rawName ->
                    val decoded = normalizeCardholderName(String(rawName, StandardCharsets.US_ASCII))
                    if (decoded.isNotBlank()) {
                        holderName = decoded
                    }
                }
            }
        }

        if (pan.length !in 12..19) return null

        return NfcCardData(
            cardNumber = pan,
            expiryDate = expiry,
            holderName = holderName,
            network = CardNetwork.detect(pan)
        )
    }

    internal fun normalizeCardholderName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ")
        if (cleaned.isBlank() || cleaned == "/" || cleaned == "^") return ""
        val parts = cleaned.split("/")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val reordered = if (parts.size == 2) {
            "${parts[1]} ${parts[0]}"
        } else {
            cleaned.replace("/", " ").trim()
        }
        return reordered.replace(Regex("\\s+"), " ").trim()
    }

    private fun findFirstTagValue(data: ByteArray, targetTagHex: String): ByteArray? {
        return findAllTagValues(data, targetTagHex).firstOrNull()
    }

    private fun findAllTagValues(data: ByteArray, targetTagHex: String): List<ByteArray> {
        val results = mutableListOf<ByteArray>()
        collectTagValues(data, targetTagHex.uppercase(), results, depth = 0)
        return results
    }

    private fun collectTagValues(
        data: ByteArray,
        targetTagHex: String,
        results: MutableList<ByteArray>,
        depth: Int
    ) {
        if (depth > 8 || data.isEmpty()) return
        var index = 0
        while (index < data.size) {
            // Skip padding bytes (0x00 / 0xFF)
            val first = data[index].toInt() and 0xFF
            if (first == 0x00 || first == 0xFF) {
                index++
                continue
            }

            // Read tag (1 or 2+ bytes)
            val tagStart = index
            val isConstructed = (first and 0x20) != 0
            index++
            if ((first and 0x1F) == 0x1F) {
                while (index < data.size) {
                    val b = data[index].toInt() and 0xFF
                    index++
                    if ((b and 0x80) == 0) break
                }
            }
            if (index >= data.size) break
            val tagHex = data.copyOfRange(tagStart, index).toHexString()

            // Read BER-TLV length
            val lenFirst = data[index].toInt() and 0xFF
            index++
            val length = if ((lenFirst and 0x80) == 0) {
                lenFirst
            } else {
                val numLenBytes = lenFirst and 0x7F
                if (numLenBytes == 0 || numLenBytes > 3 || index + numLenBytes > data.size) break
                var computed = 0
                repeat(numLenBytes) {
                    computed = (computed shl 8) or (data[index].toInt() and 0xFF)
                    index++
                }
                computed
            }

            if (length < 0 || index + length > data.size) break
            val value = data.copyOfRange(index, index + length)
            index += length

            if (tagHex == targetTagHex) {
                results.add(value)
            }
            if (isConstructed && value.isNotEmpty()) {
                collectTagValues(value, targetTagHex, results, depth + 1)
            }
        }
    }

    private fun ByteArray.toHexString(): String {
        val sb = StringBuilder(size * 2)
        for (b in this) {
            val v = b.toInt() and 0xFF
            sb.append(HEX_CHARS[v ushr 4])
            sb.append(HEX_CHARS[v and 0x0F])
        }
        return sb.toString()
    }

    private const val HEX_CHARS = "0123456789ABCDEF"
}
