package com.example.qrcontrol.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.qrcontrol.R
import com.example.qrcontrol.ui.theme.SiscomBorder

@Composable
fun InstitutionalLogos(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.logo_blanco,
            ),
            contentDescription = "IEE BCS",
            modifier = Modifier
                .weight(1f)
                .height(80.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Línea divisoria entre logotipos
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(62.dp)
                .background(SiscomBorder)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Image(
            painter = painterResource(
                id = R.drawable.siscom_texto_w,
            ),
            contentDescription = "SISCOM",
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            contentScale = ContentScale.Fit
        )
    }
}
