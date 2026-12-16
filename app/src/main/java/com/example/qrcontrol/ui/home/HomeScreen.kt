package com.example.qrcontrol.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.ui.components.*
import com.example.qrcontrol.ui.theme.*

@Composable
fun HomeScreen(
    onDesktopClick: () -> Unit = {},
) {

    MainBoxScreen {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 16.dp,
                    vertical = 18.dp
                )
                .background(
                    color = SiscomPanel,
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = SiscomBorder,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp)
        ) {
            // Botón superior derecho
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDesktopClick,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = SiscomCard,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .border(
                            width = 1.dp,
                            color = SiscomBorder,
                            shape = RoundedCornerShape(10.dp),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = "Login",
                        tint = SiscomPrimaryText,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            // Logotipos institucionales
            InstitutionalLogos()
            Spacer(modifier = Modifier.height(36.dp))
            // Encabezado pequeño
            Text(
                text = "VOTE COUNTING SYSTEM",
                color = SiscomPrimaryText,
                fontSize = 14.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Título principal
            Text(
                text = "Secure, centralized electoral information",
                color = SiscomPrimaryText,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(16.dp))
            // Descripción principal
            Text(
                text = "Access administrative tools and track the electoral process.",
                color = SiscomSecondaryText,
                fontSize = 15.sp,
                lineHeight = 26.sp,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(40.dp))
            // Tarjetas informativas
            FeatureCard(
                title = "Protected access",
                description = "Institutional credentials and secure sessions."
            )
            Spacer(modifier = Modifier.height(12.dp))
            FeatureCard(
                title = "Centralized data",
                description = "Authorized information in one place."
            )
            Spacer(modifier = Modifier.height(12.dp))
            FeatureCard(
                title = "Tracked activity",
                description = "Record of administrative actions."
            )
        }
    }
}

@AppPreview
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
