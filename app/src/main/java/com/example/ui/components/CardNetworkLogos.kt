package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CardNetwork

@Composable
fun CardNetworkBadge(
    network: CardNetwork,
    modifier: Modifier = Modifier,
    isDarkCard: Boolean = false,
    width: Dp = 52.dp,
    height: Dp = 26.dp
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        when (network) {
            CardNetwork.MASTERCARD -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_mastercard),
                    contentDescription = "Mastercard",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.VISA -> {
                val visaRes = if (isDarkCard) R.drawable.ic_logo_visa_white else R.drawable.ic_logo_visa
                Image(
                    painter = painterResource(id = visaRes),
                    contentDescription = "Visa",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.RUPAY -> {
                val rupayRes = if (isDarkCard) R.drawable.ic_logo_rupay_white else R.drawable.ic_logo_rupay
                Image(
                    painter = painterResource(id = rupayRes),
                    contentDescription = "RuPay",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
            CardNetwork.AMERICAN_EXPRESS -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_amex),
                    contentDescription = "American Express",
                    modifier = Modifier.size(width = width, height = height),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
