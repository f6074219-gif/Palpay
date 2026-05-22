package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentCard

// Color Themes for Credit/Debit Cards
object CardThemes {
    val IndigoGrad = Brush.linearGradient(
        colors = listOf(Color(0xFF3F51B5), Color(0xFF1E88E5), Color(0xFF0D47A1))
    )
    val SunsetGrad = Brush.linearGradient(
        colors = listOf(Color(0xFFFF5722), Color(0xFFF4511E), Color(0xFFD84315), Color(0xFF8E24AA))
    )
    val CharcoalGrad = Brush.linearGradient(
        colors = listOf(Color(0xFF37474F), Color(0xFF263238), Color(0xFF1A237E), Color(0xFF111111))
    )
    val TealGrad = Brush.linearGradient(
        colors = listOf(Color(0xFF009688), Color(0xFF00796B), Color(0xFF004D40), Color(0xFF00E676))
    )
    val EmeraldGrad = Brush.linearGradient(
        colors = listOf(Color(0xFF4CAF50), Color(0xFF2E7D32), Color(0xFF1B5E20))
    )

    fun getThemeBrush(themeName: String): Brush {
        return when (themeName.uppercase()) {
            "INDIGO" -> IndigoGrad
            "SUNSET" -> SunsetGrad
            "CHARCOAL" -> CharcoalGrad
            "TEAL" -> TealGrad
            else -> EmeraldGrad
        }
    }
}

@Composable
fun TransactionStatusDialog(
    status: String?,
    onDismiss: () -> Unit
) {
    if (status == null) return

    val isError = status.startsWith("ERROR")
    val isSuccess = status.startsWith("SUCCESS")
    val cleanMessage = status.replace("ERROR: ", "").replace("SUCCESS: ", "")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = when {
                    isError -> Icons.Default.Error
                    isSuccess -> Icons.Default.CheckCircle
                    else -> Icons.Default.Info
                },
                contentDescription = null,
                tint = when {
                    isError -> MaterialTheme.colorScheme.error
                    isSuccess -> Color(0xFF2E7D32)
                    else -> MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(52.dp)
            )
        },
        title = {
            Text(
                text = when {
                    isError -> "Transaction Failed"
                    isSuccess -> "Transaction Successful"
                    else -> "Information"
                },
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = cleanMessage,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isError -> MaterialTheme.colorScheme.error
                        isSuccess -> Color(0xFF2E7D32)
                        else -> MaterialTheme.colorScheme.primary
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .testTag("dialog_confirm_button")
            ) {
                Text("Dismiss", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun CardGraphic(
    card: PaymentCard,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val gradient = CardThemes.getThemeBrush(card.cardTheme)
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(gradient)
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(24.dp)
            .testTag("card_graphic_${card.id}")
    ) {
        // Hologram & Background details using drawBehind
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Shiny Smart Chip
            drawRoundRect(
                color = Color(0xFFFFD54F),
                topLeft = Offset(0f, size.height * 0.15f),
                size = Size(100f, 75f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Smart Chip gold gridlines
            drawRoundRect(
                color = Color(0xFFD84315),
                topLeft = Offset(5f, size.height * 0.2f),
                size = Size(90f, 65f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 2f)
            )
            // Abstract futuristic waves
            clipRect {
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.5f,
                    center = Offset(size.width, size.height)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.03f),
                    radius = size.width * 0.7f,
                    center = Offset(size.width, size.height)
                )
            }
        }

        // Card Info Layout
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PalPay Platinum",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                
                // Credit Card Network Icon Graphic
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color(0xFFFF5722).copy(alpha = 0.85f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = (-12).dp)
                            .size(24.dp)
                            .background(Color(0xFFFFC107).copy(alpha = 0.75f), CircleShape)
                    )
                    Text(
                        text = card.cardType,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        modifier = Modifier.offset(x = (-8).dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card Number masked
            Text(
                text = card.cardNumber,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Start,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "CARDHOLDER",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = card.holderName,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "EXPIRES",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = card.expiryDate,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CurrencyOption(
    symbol: String,
    code: String,
    name: String,
    amount: Double,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
        border = if (isActive) CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))) else null,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("currency_option_$code")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = code, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    Text(text = name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = "$symbol${String.format("%.2f", amount)}",
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SimpleWalletTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    testTag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = true,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    )
}
