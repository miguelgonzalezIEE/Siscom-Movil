package com.example.qrcontrol.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qrcontrol.ui.theme.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height

/**
 * Muestra la etiqueta superior de cada campo para conservar el orden visual del formulario.
 */
@Composable
fun FormLabel(text: String) {
    Text(
        text = text,
        color = SiscomPrimaryText,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}

/**
 * Campo reutilizable con el borde, colores e iconos consistentes con el diseño SISCOM.
 */
@Composable
fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                color = SiscomSecondaryText,
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SiscomPrimaryText,
            unfocusedTextColor = SiscomPrimaryText,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = SiscomPrimaryText,
            unfocusedBorderColor = SiscomBorder,
            focusedLeadingIconColor = SiscomPrimaryText,
            unfocusedLeadingIconColor = SiscomSecondaryText,
            focusedTrailingIconColor = SiscomPrimaryText,
            unfocusedTrailingIconColor = SiscomSecondaryText,
            cursorColor = SiscomAccent,
        ),
        shape = RoundedCornerShape(8.dp),
    )
}

/**
 * Botón delineado reutilizable con el estilo visual de SISCOM.
 *
 * La pantalla que lo usa define el texto y la acción; este componente solo
 * mantiene las medidas, bordes y colores consistentes.
 */
@Composable
fun OutLinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = 1.dp,
            color = SiscomBorder,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = SiscomPrimaryText,
        ),
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
        )
    }
}