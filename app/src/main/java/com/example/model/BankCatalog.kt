package com.example.model

import androidx.compose.ui.graphics.Color

enum class BankRegion(val label: String) {
    INDIAN_MAJOR("Indian Public & Private"),
    INDIAN_SFB_PAYMENTS("Small Finance & Payments"),
    INDIAN_COOP_NEO("Co-op, Neo & Issuers"),
    ASIAN_REGIONAL("Asian & Regional"),
    GLOBAL("Global Banks")
}

data class BankEntry(
    val id: String,
    val name: String,
    val shortName: String,
    val monogram: String,
    val region: BankRegion,
    val brandPrimaryColor: Color,
    val brandTextColor: Color = Color.White,
    val defaultTheme: CardColorTheme = CardColorTheme.BLUE,
    val aliases: List<String> = emptyList()
)

object BankCatalog {
    const val OTHER_BANK_ID = "OTHER"

    val banks: List<BankEntry> = listOf(
        // --- Indian Public & Private Banks (33) ---
        BankEntry("sbi", "State Bank of India (SBI)", "SBI", "SBI", BankRegion.INDIAN_MAJOR, Color(0xFF1D4ED8), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("state bank", "sbi")),
        BankEntry("hdfc", "HDFC Bank", "HDFC", "HD", BankRegion.INDIAN_MAJOR, Color(0xFF004C8F), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("hdfc")),
        BankEntry("icici", "ICICI Bank", "ICICI", "IC", BankRegion.INDIAN_MAJOR, Color(0xFFB02A30), Color.White, CardColorTheme.CRIMSON_GRID, listOf("icici")),
        BankEntry("axis", "Axis Bank", "Axis", "AX", BankRegion.INDIAN_MAJOR, Color(0xFF97144D), Color.White, CardColorTheme.ROYAL_BURGUNDY, listOf("axis")),
        BankEntry("kotak", "Kotak Mahindra Bank", "Kotak", "KM", BankRegion.INDIAN_MAJOR, Color(0xFFED1C24), Color.White, CardColorTheme.ORANGE, listOf("kotak", "kotak mahindra")),
        BankEntry("pnb", "Punjab National Bank (PNB)", "PNB", "PN", BankRegion.INDIAN_MAJOR, Color(0xFFA20A3A), Color.White, CardColorTheme.ROYAL_BURGUNDY, listOf("pnb", "punjab national")),
        BankEntry("bob", "Bank of Baroda", "BoB", "BB", BankRegion.INDIAN_MAJOR, Color(0xFFF26522), Color.White, CardColorTheme.ORANGE, listOf("bob", "baroda")),
        BankEntry("canara", "Canara Bank", "Canara", "CB", BankRegion.INDIAN_MAJOR, Color(0xFF009FE3), Color.White, CardColorTheme.BLUE, listOf("canara")),
        BankEntry("union", "Union Bank of India", "Union", "UB", BankRegion.INDIAN_MAJOR, Color(0xFF004B8D), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("union bank")),
        BankEntry("boi", "Bank of India", "BoI", "BI", BankRegion.INDIAN_MAJOR, Color(0xFF005AA7), Color.White, CardColorTheme.BLUE, listOf("boi", "bank of india")),
        BankEntry("indian", "Indian Bank", "Indian", "IB", BankRegion.INDIAN_MAJOR, Color(0xFF003B73), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("indian bank")),
        BankEntry("central", "Central Bank of India", "Central", "CBI", BankRegion.INDIAN_MAJOR, Color(0xFF006CB7), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("central bank")),
        BankEntry("iob", "Indian Overseas Bank", "IOB", "IO", BankRegion.INDIAN_MAJOR, Color(0xFF00549F), Color.White, CardColorTheme.BLUE, listOf("iob", "overseas")),
        BankEntry("uco", "UCO Bank", "UCO", "UC", BankRegion.INDIAN_MAJOR, Color(0xFF0072BC), Color.White, CardColorTheme.DEEP_TEAL, listOf("uco")),
        BankEntry("bom", "Bank of Maharashtra", "BoM", "BM", BankRegion.INDIAN_MAJOR, Color(0xFF0072CE), Color.White, CardColorTheme.BLUE, listOf("maharashtra", "bom")),
        BankEntry("psb", "Punjab & Sind Bank", "P&S", "PS", BankRegion.INDIAN_MAJOR, Color(0xFF15803D), Color.White, CardColorTheme.EMERALD_NOIR, listOf("punjab and sind", "psb")),
        BankEntry("indusind", "IndusInd Bank", "IndusInd", "IN", BankRegion.INDIAN_MAJOR, Color(0xFF832729), Color.White, CardColorTheme.ROYAL_BURGUNDY, listOf("indusind")),
        BankEntry("idfc", "IDFC FIRST Bank", "IDFC", "ID", BankRegion.INDIAN_MAJOR, Color(0xFF9C1D26), Color.White, CardColorTheme.CRIMSON_GRID, listOf("idfc", "idfc first")),
        BankEntry("yes", "Yes Bank", "Yes", "YB", BankRegion.INDIAN_MAJOR, Color(0xFF005197), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("yes bank")),
        BankEntry("federal", "Federal Bank", "Federal", "FB", BankRegion.INDIAN_MAJOR, Color(0xFF004F9F), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("federal")),
        BankEntry("rbl", "RBL Bank", "RBL", "RB", BankRegion.INDIAN_MAJOR, Color(0xFF1C3F94), Color.White, CardColorTheme.ELECTRIC_INDIGO, listOf("rbl", "ratnakar")),
        BankEntry("bandhan", "Bandhan Bank", "Bandhan", "BN", BankRegion.INDIAN_MAJOR, Color(0xFF0B4EA2), Color.White, CardColorTheme.BLUE, listOf("bandhan")),
        BankEntry("sib", "South Indian Bank", "SIB", "SI", BankRegion.INDIAN_MAJOR, Color(0xFFBA1C21), Color.White, CardColorTheme.CRIMSON_GRID, listOf("south indian", "sib")),
        BankEntry("kvb", "Karur Vysya Bank", "KVB", "KV", BankRegion.INDIAN_MAJOR, Color(0xFF006A4E), Color.White, CardColorTheme.EMERALD, listOf("karur vysya", "kvb")),
        BankEntry("cub", "City Union Bank", "CUB", "CU", BankRegion.INDIAN_MAJOR, Color(0xFF1D4E89), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("city union", "cub")),
        BankEntry("tmb", "Tamilnad Mercantile Bank", "TMB", "TM", BankRegion.INDIAN_MAJOR, Color(0xFF6B21A8), Color.White, CardColorTheme.VIOLET, listOf("tamilnad", "tmb")),
        BankEntry("karnataka", "Karnataka Bank", "KTK", "KB", BankRegion.INDIAN_MAJOR, Color(0xFF6D28D9), Color.White, CardColorTheme.VIOLET, listOf("karnataka", "ktk")),
        BankEntry("dhanlaxmi", "Dhanlaxmi Bank", "Dhanlaxmi", "DL", BankRegion.INDIAN_MAJOR, Color(0xFF7C2D12), Color.White, CardColorTheme.ESPRESSO_CREAM, listOf("dhanlaxmi")),
        BankEntry("jk", "Jammu & Kashmir Bank", "J&K", "JK", BankRegion.INDIAN_MAJOR, Color(0xFF15803D), Color.White, CardColorTheme.EMERALD, listOf("jammu", "kashmir", "j&k")),
        BankEntry("nainital", "Nainital Bank", "Nainital", "NT", BankRegion.INDIAN_MAJOR, Color(0xFFB45309), Color.White, CardColorTheme.GOLD_METAL, listOf("nainital")),
        BankEntry("csb", "CSB Bank", "CSB", "CS", BankRegion.INDIAN_MAJOR, Color(0xFF0F766E), Color.White, CardColorTheme.DEEP_TEAL, listOf("csb", "catholic syrian")),
        BankEntry("dcb", "DCB Bank", "DCB", "DC", BankRegion.INDIAN_MAJOR, Color(0xFF0369A1), Color.White, CardColorTheme.BLUE, listOf("dcb")),
        BankEntry("idbi", "IDBI Bank", "IDBI", "IDB", BankRegion.INDIAN_MAJOR, Color(0xFF007A3D), Color.White, CardColorTheme.EMERALD_NOIR, listOf("idbi")),

        // --- Indian Small Finance & Payments Banks (17) ---
        BankEntry("airtel_pb", "Airtel Payments Bank", "Airtel PB", "AP", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFFE40000), Color.White, CardColorTheme.CRIMSON_GRID, listOf("airtel")),
        BankEntry("jio_pb", "Jio Payments Bank", "Jio PB", "JP", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF0A2885), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("jio")),
        BankEntry("paytm_pb", "Paytm Payments Bank", "Paytm PB", "PT", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF00BAF2), Color(0xFF111111), CardColorTheme.ARCTIC_FROST, listOf("paytm")),
        BankEntry("ippb", "India Post Payments Bank (IPPB)", "IPPB", "IP", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFFB91C1C), Color.White, CardColorTheme.CRIMSON_GRID, listOf("ippb", "india post")),
        BankEntry("fino_pb", "Fino Payments Bank", "Fino", "FP", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF0284C7), Color.White, CardColorTheme.BLUE, listOf("fino")),
        BankEntry("nsdl_pb", "NSDL Payments Bank", "NSDL PB", "NS", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF1E3A8A), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("nsdl")),
        BankEntry("au_sfb", "AU Small Finance Bank", "AU SFB", "AU", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF6B2D5C), Color.White, CardColorTheme.VIOLET, listOf("au bank", "au sfb")),
        BankEntry("equitas_sfb", "Equitas Small Finance Bank", "Equitas", "EQ", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF1D4ED8), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("equitas")),
        BankEntry("ujjivan_sfb", "Ujjivan Small Finance Bank", "Ujjivan", "UJ", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF047857), Color.White, CardColorTheme.EMERALD_NOIR, listOf("ujjivan")),
        BankEntry("jana_sfb", "Jana Small Finance Bank", "Jana", "JN", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFFD97706), Color(0xFF111111), CardColorTheme.GOLD_METAL, listOf("jana")),
        BankEntry("suryoday_sfb", "Suryoday Small Finance Bank", "Suryoday", "SY", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFFEA580C), Color.White, CardColorTheme.ORANGE, listOf("suryoday")),
        BankEntry("utkarsh_sfb", "Utkarsh Small Finance Bank", "Utkarsh", "UT", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF5B21B6), Color.White, CardColorTheme.VIOLET, listOf("utkarsh")),
        BankEntry("esaf_sfb", "ESAF Small Finance Bank", "ESAF", "ES", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF0F766E), Color.White, CardColorTheme.DEEP_TEAL, listOf("esaf")),
        BankEntry("capital_sfb", "Capital Small Finance Bank", "Capital SFB", "CP", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF1E40AF), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("capital sfb")),
        BankEntry("shivalik_sfb", "Shivalik Small Finance Bank", "Shivalik", "SH", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF0E7490), Color.White, CardColorTheme.DEEP_TEAL, listOf("shivalik")),
        BankEntry("unity_sfb", "Unity Small Finance Bank", "Unity", "UN", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF334155), Color.White, CardColorTheme.PLATINUM_SLATE, listOf("unity sfb")),
        BankEntry("northeast_sfb", "North East Small Finance Bank", "NE SFB", "NE", BankRegion.INDIAN_SFB_PAYMENTS, Color(0xFF15803D), Color.White, CardColorTheme.EMERALD, listOf("north east", "nesfb")),

        // --- Indian Co-op, Neo & Card Issuers (14) ---
        BankEntry("saraswat", "Saraswat Bank", "Saraswat", "SW", BankRegion.INDIAN_COOP_NEO, Color(0xFFD97706), Color(0xFF111111), CardColorTheme.GOLD_METAL, listOf("saraswat")),
        BankEntry("cosmos", "Cosmos Bank", "Cosmos", "CM", BankRegion.INDIAN_COOP_NEO, Color(0xFF0369A1), Color.White, CardColorTheme.BLUE, listOf("cosmos")),
        BankEntry("abhyudaya", "Abhyudaya Co-op Bank", "Abhyudaya", "AB", BankRegion.INDIAN_COOP_NEO, Color(0xFF7C2D12), Color.White, CardColorTheme.TERRACOTTA_CLAY, listOf("abhyudaya")),
        BankEntry("svc", "SVC Co-operative Bank", "SVC", "SVC", BankRegion.INDIAN_COOP_NEO, Color(0xFF1E3A8A), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("svc")),
        BankEntry("tjsb", "TJSB Sahakari Bank", "TJSB", "TJ", BankRegion.INDIAN_COOP_NEO, Color(0xFF9A3412), Color.White, CardColorTheme.ESPRESSO_CREAM, listOf("tjsb")),
        BankEntry("jupiter", "Jupiter", "Jupiter", "JU", BankRegion.INDIAN_COOP_NEO, Color(0xFFE15B46), Color.White, CardColorTheme.SUNSET_CORAL, listOf("jupiter")),
        BankEntry("fi", "Fi Money", "Fi", "FI", BankRegion.INDIAN_COOP_NEO, Color(0xFF00B899), Color.White, CardColorTheme.DEEP_TEAL, listOf("fi money", "epifi")),
        BankEntry("onecard", "OneCard", "OneCard", "1C", BankRegion.INDIAN_COOP_NEO, Color(0xFF111827), Color.White, CardColorTheme.OBSIDIAN_GOLD, listOf("onecard", "one card")),
        BankEntry("slice", "Slice", "Slice", "SL", BankRegion.INDIAN_COOP_NEO, Color(0xFF6C3CE9), Color.White, CardColorTheme.VIOLET, listOf("slice")),
        BankEntry("uni", "Uni Cards", "Uni", "UN", BankRegion.INDIAN_COOP_NEO, Color(0xFF18181B), Color(0xFFFACC15), CardColorTheme.OBSIDIAN_GOLD, listOf("uni card")),
        BankEntry("scapia", "Scapia", "Scapia", "SC", BankRegion.INDIAN_COOP_NEO, Color(0xFF0F172A), Color.White, CardColorTheme.PLATINUM_SLATE, listOf("scapia")),
        BankEntry("niyo", "Niyo", "Niyo", "NY", BankRegion.INDIAN_COOP_NEO, Color(0xFF0284C7), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("niyo", "niyo global")),
        BankEntry("cred", "CRED", "CRED", "CR", BankRegion.INDIAN_COOP_NEO, Color(0xFF09090B), Color.White, CardColorTheme.CARBON_WEAVE, listOf("cred")),
        BankEntry("bajaj", "Bajaj Finserv", "Bajaj", "BF", BankRegion.INDIAN_COOP_NEO, Color(0xFF0072BC), Color.White, CardColorTheme.BLUE, listOf("bajaj", "bajaj finserv")),

        // --- Asian & Regional Banks (27) ---
        BankEntry("dbs", "DBS Bank", "DBS", "DB", BankRegion.ASIAN_REGIONAL, Color(0xFFFF3333), Color.White, CardColorTheme.CRIMSON_GRID, listOf("dbs", "posb")),
        BankEntry("ocbc", "OCBC Bank", "OCBC", "OC", BankRegion.ASIAN_REGIONAL, Color(0xFFDC143C), Color.White, CardColorTheme.CRIMSON_GRID, listOf("ocbc")),
        BankEntry("uob", "UOB", "UOB", "UO", BankRegion.ASIAN_REGIONAL, Color(0xFF0033A0), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("uob")),
        BankEntry("hsbc", "HSBC", "HSBC", "HS", BankRegion.ASIAN_REGIONAL, Color(0xFFDB0011), Color.White, CardColorTheme.CRIMSON_GRID, listOf("hsbc")),
        BankEntry("sc_global", "Standard Chartered", "StanChart", "SC", BankRegion.ASIAN_REGIONAL, Color(0xFF0473EA), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("standard chartered", "stanchart")),
        BankEntry("citi", "Citibank", "Citi", "CI", BankRegion.ASIAN_REGIONAL, Color(0xFF003B70), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("citi", "citibank")),
        BankEntry("maybank", "Maybank", "Maybank", "MB", BankRegion.ASIAN_REGIONAL, Color(0xFFFFC72C), Color(0xFF111111), CardColorTheme.CYBER_YELLOW, listOf("maybank")),
        BankEntry("cimb", "CIMB Bank", "CIMB", "CM", BankRegion.ASIAN_REGIONAL, Color(0xFF790008), Color.White, CardColorTheme.ROYAL_BURGUNDY, listOf("cimb")),
        BankEntry("public_bank", "Public Bank", "Public", "PB", BankRegion.ASIAN_REGIONAL, Color(0xFFC8102E), Color.White, CardColorTheme.CRIMSON_GRID, listOf("public bank")),
        BankEntry("rhb", "RHB Bank", "RHB", "RH", BankRegion.ASIAN_REGIONAL, Color(0xFF0067B1), Color.White, CardColorTheme.BLUE, listOf("rhb")),
        BankEntry("mufg", "MUFG Bank", "MUFG", "MU", BankRegion.ASIAN_REGIONAL, Color(0xFFD91E18), Color.White, CardColorTheme.CRIMSON_GRID, listOf("mufg", "mitsubishi")),
        BankEntry("smbc", "SMBC", "SMBC", "SM", BankRegion.ASIAN_REGIONAL, Color(0xFF004831), Color.White, CardColorTheme.EMERALD, listOf("smbc", "sumitomo")),
        BankEntry("mizuho", "Mizuho Bank", "Mizuho", "MZ", BankRegion.ASIAN_REGIONAL, Color(0xFF003087), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("mizuho")),
        BankEntry("rakuten", "Rakuten Card", "Rakuten", "RK", BankRegion.ASIAN_REGIONAL, Color(0xFFBF0000), Color.White, CardColorTheme.CRIMSON_GRID, listOf("rakuten")),
        BankEntry("shinhan", "Shinhan Bank", "Shinhan", "SH", BankRegion.ASIAN_REGIONAL, Color(0xFF0046FF), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("shinhan")),
        BankEntry("kb", "KB Kookmin Bank", "KB", "KB", BankRegion.ASIAN_REGIONAL, Color(0xFFFFBC00), Color(0xFF111111), CardColorTheme.CYBER_YELLOW, listOf("kb", "kookmin")),
        BankEntry("hana", "Hana Bank", "Hana", "HN", BankRegion.ASIAN_REGIONAL, Color(0xFF008485), Color.White, CardColorTheme.DEEP_TEAL, listOf("hana")),
        BankEntry("woori", "Woori Bank", "Woori", "WR", BankRegion.ASIAN_REGIONAL, Color(0xFF0067AC), Color.White, CardColorTheme.BLUE, listOf("woori")),
        BankEntry("cathay", "Cathay United Bank", "Cathay", "CU", BankRegion.ASIAN_REGIONAL, Color(0xFF009A44), Color.White, CardColorTheme.EMERALD, listOf("cathay")),
        BankEntry("ctbc", "CTBC Bank", "CTBC", "CT", BankRegion.ASIAN_REGIONAL, Color(0xFF007A78), Color.White, CardColorTheme.DEEP_TEAL, listOf("ctbc")),
        BankEntry("bangkok", "Bangkok Bank", "BBL", "BB", BankRegion.ASIAN_REGIONAL, Color(0xFF1E4598), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("bangkok bank", "bbl")),
        BankEntry("kasikorn", "Kasikornbank (KBank)", "KBank", "KK", BankRegion.ASIAN_REGIONAL, Color(0xFF138F2D), Color.White, CardColorTheme.EMERALD_NOIR, listOf("kasikorn", "kbank")),
        BankEntry("scb_thai", "Siam Commercial Bank (SCB)", "SCB", "SB", BankRegion.ASIAN_REGIONAL, Color(0xFF4E2A84), Color.White, CardColorTheme.VIOLET, listOf("scb", "siam commercial")),
        BankEntry("mandiri", "Bank Mandiri", "Mandiri", "MD", BankRegion.ASIAN_REGIONAL, Color(0xFF003D79), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("mandiri")),
        BankEntry("bca", "Bank Central Asia (BCA)", "BCA", "BC", BankRegion.ASIAN_REGIONAL, Color(0xFF0066AE), Color.White, CardColorTheme.BLUE, listOf("bca")),
        BankEntry("bdo", "BDO Unibank", "BDO", "BD", BankRegion.ASIAN_REGIONAL, Color(0xFF004B87), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("bdo")),
        BankEntry("bpi", "Bank of the Philippine Islands (BPI)", "BPI", "BP", BankRegion.ASIAN_REGIONAL, Color(0xFFB11116), Color.White, CardColorTheme.CRIMSON_GRID, listOf("bpi")),

        // --- Global Banks (16) to surpass 100+ total ---
        BankEntry("chase", "Chase", "Chase", "CH", BankRegion.GLOBAL, Color(0xFF117ACA), Color.White, CardColorTheme.BLUE, listOf("chase", "jpmorgan")),
        BankEntry("bofa", "Bank of America", "BofA", "BA", BankRegion.GLOBAL, Color(0xFFE31837), Color.White, CardColorTheme.CRIMSON_GRID, listOf("bofa", "bank of america")),
        BankEntry("barclays", "Barclays", "Barclays", "BL", BankRegion.GLOBAL, Color(0xFF00AEEF), Color(0xFF111111), CardColorTheme.ARCTIC_FROST, listOf("barclays")),
        BankEntry("capital_one", "Capital One", "CapOne", "C1", BankRegion.GLOBAL, Color(0xFF004977), Color.White, CardColorTheme.MIDNIGHT_VELVET, listOf("capital one")),
        BankEntry("wells_fargo", "Wells Fargo", "Wells", "WF", BankRegion.GLOBAL, Color(0xFFD71E28), Color.White, CardColorTheme.CRIMSON_GRID, listOf("wells fargo")),
        BankEntry("amex", "American Express", "Amex", "AX", BankRegion.GLOBAL, Color(0xFF016FD0), Color.White, CardColorTheme.COBALT_BLUEPRINT, listOf("amex", "american express")),
        BankEntry("goldman", "Goldman Sachs (Marcus)", "Marcus", "GS", BankRegion.GLOBAL, Color(0xFF2C5282), Color.White, CardColorTheme.PLATINUM_SLATE, listOf("goldman", "marcus", "apple card")),
        BankEntry("lloyds", "Lloyds Bank", "Lloyds", "LL", BankRegion.GLOBAL, Color(0xFF006A4D), Color.White, CardColorTheme.EMERALD, listOf("lloyds")),
        BankEntry("natwest", "NatWest", "NatWest", "NW", BankRegion.GLOBAL, Color(0xFF42145F), Color.White, CardColorTheme.VIOLET, listOf("natwest")),
        BankEntry("revolut", "Revolut", "Revolut", "RV", BankRegion.GLOBAL, Color(0xFF191C1F), Color.White, CardColorTheme.CARBON_WEAVE, listOf("revolut")),
        BankEntry("monzo", "Monzo", "Monzo", "MZ", BankRegion.GLOBAL, Color(0xFFFF4D4D), Color.White, CardColorTheme.SUNSET_CORAL, listOf("monzo")),
        BankEntry("wise", "Wise", "Wise", "WS", BankRegion.GLOBAL, Color(0xFF9FE870), Color(0xFF111111), CardColorTheme.LIME_POP, listOf("wise", "transferwise")),
        BankEntry("bnp", "BNP Paribas", "BNP", "BN", BankRegion.GLOBAL, Color(0xFF00915A), Color.White, CardColorTheme.EMERALD_NOIR, listOf("bnp")),
        BankEntry("deutsche", "Deutsche Bank", "DB", "DB", BankRegion.GLOBAL, Color(0xFF0018A8), Color.White, CardColorTheme.ELECTRIC_INDIGO, listOf("deutsche")),
        BankEntry("santander", "Santander", "Santander", "ST", BankRegion.GLOBAL, Color(0xFFEC0000), Color.White, CardColorTheme.CRIMSON_GRID, listOf("santander")),
        BankEntry("anz", "ANZ", "ANZ", "AZ", BankRegion.GLOBAL, Color(0xFF007DBA), Color.White, CardColorTheme.BLUE, listOf("anz")),
        BankEntry("commbank", "Commonwealth Bank", "CommBank", "CB", BankRegion.GLOBAL, Color(0xFFFFCC00), Color(0xFF111111), CardColorTheme.CYBER_YELLOW, listOf("commbank", "commonwealth")),
        BankEntry("westpac", "Westpac", "Westpac", "WP", BankRegion.GLOBAL, Color(0xFFD5002B), Color.White, CardColorTheme.CRIMSON_GRID, listOf("westpac")),
        BankEntry("td", "TD Bank", "TD", "TD", BankRegion.GLOBAL, Color(0xFF00B624), Color.White, CardColorTheme.EMERALD, listOf("td bank")),
        BankEntry("boc", "Bank of China", "BoC", "BC", BankRegion.GLOBAL, Color(0xFFB81C22), Color.White, CardColorTheme.CRIMSON_GRID, listOf("bank of china"))
    )

    fun findById(id: String?): BankEntry? {
        if (id.isNullOrBlank() || id == OTHER_BANK_ID) return null
        return banks.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }
    }

    /**
     * Searches banks by prefix, substring, alias, or monogram with fuzzy scoring.
     * Exact/prefix matches appear first so live recommendations feel instant.
     */
    fun search(query: String, limit: Int = banks.size): List<BankEntry> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return banks.take(limit)

        val scored = banks.mapNotNull { entry ->
            val nameLower = entry.name.lowercase()
            val shortLower = entry.shortName.lowercase()
            val score = when {
                shortLower == clean || entry.aliases.any { it == clean } -> 100
                nameLower == clean -> 98
                shortLower.startsWith(clean) || entry.aliases.any { it.startsWith(clean) } -> 90
                nameLower.startsWith(clean) -> 85
                nameLower.split(" ", "(", ")", "-", "&").any { it.startsWith(clean) } -> 75
                nameLower.contains(clean) || shortLower.contains(clean) ||
                    entry.aliases.any { it.contains(clean) } -> 60
                isSubsequenceMatch(clean, shortLower) || isSubsequenceMatch(clean, nameLower) -> 30
                else -> 0
            }
            if (score > 0) entry to score else null
        }

        return scored
            .sortedWith(compareByDescending<Pair<BankEntry, Int>> { it.second }.thenBy { it.first.name })
            .take(limit)
            .map { it.first }
    }

    /**
     * Returns the single best logo recommendation when the user types a bank name manually.
     */
    fun bestRecommendation(query: String, currentBankId: String): BankEntry? {
        val clean = query.trim()
        if (clean.length < 2) return null
        val best = search(clean, limit = 1).firstOrNull() ?: return null
        if (best.id.equals(currentBankId, ignoreCase = true)) return null
        return best
    }

    private fun isSubsequenceMatch(needle: String, haystack: String): Boolean {
        if (needle.length < 3) return false
        var ni = 0
        for (ch in haystack) {
            if (ch == needle[ni]) {
                ni++
                if (ni == needle.length) return true
            }
        }
        return false
    }
}
