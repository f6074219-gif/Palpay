package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentCard
import com.example.ui.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsScreen(
    viewModel: WalletViewModel
) {
    val allCards by viewModel.allCards.collectAsState()
    var showAddCardDialog by remember { mutableStateOf(false) }
    var selectedForRemoval by remember { mutableStateOf<PaymentCard?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Cards & Funding", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCardDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_card")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Link Card")
            }
        }
    ) { innerPadding ->
        if (allCards.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CreditCardOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Cards Linked",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Link a debit or credit card to load funds securely into your wallet instantly.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { showAddCardDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("inline_add_card_btn")
                ) {
                    Text("Link a Card now", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Linked funding cards & limits:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(allCards) { card ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Render physical visual representation
                            CardGraphic(card = card)

                            // Controls and specs for the card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Card Limit:",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "$${String.format("%,.0f", card.limit)} USD",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    if (card.isDefault) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF2E7D32),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Default Funding Method",
                                                fontSize = 11.sp,
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Set as default",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { viewModel.setDefaultCard(card.id) }
                                                .testTag("set_default_card_${card.id}")
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { selectedForRemoval = card },
                                    modifier = Modifier.testTag("delete_card_btn_${card.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Unlink funding card",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Modal to remove/unlink card
    selectedForRemoval?.let { card ->
        AlertDialog(
            onDismissRequest = { selectedForRemoval = null },
            title = { Text("Unlink Credit Card", fontWeight = FontWeight.Bold) },
            text = { Text("Are you absolutely sure you want to remove the card ending in *${card.cardNumber.takeLast(4)}? This is irreversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeCard(card)
                        selectedForRemoval = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_card_removal")
                ) {
                    Text("Remove", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedForRemoval = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal forms to link new credit card
    if (showAddCardDialog) {
        AddCardFormDialog(
            viewModel = viewModel,
            onDismiss = { showAddCardDialog = false }
        )
    }

    // Status dialogue handling
    val status by viewModel.transactionStatus.collectAsState()
    TransactionStatusDialog(status = status, onDismiss = { viewModel.clearTransactionStatus() })
}

@Composable
fun AddCardFormDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    var rawCardNo by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var rawExpiry by remember { mutableStateOf("") }
    var rawCvv by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("VISA") }
    var selectedTheme by remember { mutableStateOf("INDIGO") }
    var rawLimit by remember { mutableStateOf("15000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Funding Card", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                // Interactive Card visual preview in form! (Super slick!)
                val previewCard = PaymentCard(
                    id = -1,
                    cardNumber = if (rawCardNo.isEmpty()) "•••• •••• •••• ••••" else "•••• •••• •••• " + rawCardNo.takeLast(4),
                    holderName = if (holder.isEmpty()) "YOUR NAME HERE" else holder,
                    expiryDate = if (rawExpiry.isEmpty()) "MM/YY" else rawExpiry,
                    cardType = selectedBrand,
                    cardTheme = selectedTheme,
                    isDefault = false
                )
                CardGraphic(card = previewCard)

                SimpleWalletTextField(
                    value = rawCardNo,
                    onValueChange = { if (it.length <= 16) rawCardNo = it },
                    label = "16-Digit Card Number",
                    placeholder = "0000 0000 0000 0000",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                    testTag = "input_new_card_no"
                )

                SimpleWalletTextField(
                    value = holder,
                    onValueChange = { holder = it },
                    label = "Cardholder Name",
                    placeholder = "e.g. ALEX MERCER",
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    testTag = "input_new_card_holder"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SimpleWalletTextField(
                            value = rawExpiry,
                            onValueChange = { if (it.length <= 5) rawExpiry = it },
                            label = "Expiry",
                            placeholder = "MM/YY",
                            keyboardType = KeyboardType.Number,
                            testTag = "input_new_card_expiry"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        SimpleWalletTextField(
                            value = rawCvv,
                            onValueChange = { if (it.length <= 3) rawCvv = it },
                            label = "CVV",
                            placeholder = "123",
                            keyboardType = KeyboardType.Number,
                            testTag = "input_new_card_cvv"
                        )
                    }
                }

                // Brand Selector Icons
                Column {
                    Text("Select Card Network:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("VISA", "MASTERCARD", "AMEX").forEach { b ->
                            val activeBrand = selectedBrand == b
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (activeBrand) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = if (activeBrand) 2.dp else 0.dp,
                                        color = if (activeBrand) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedBrand = b }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = b, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Theme Palette Selector Row
                Column {
                    Text("Select Card Layout Theme:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // INDIGO, SUNSET, CHARCOAL, TEAL
                        mapOf(
                            "INDIGO" to Color(0xFF1E88E5),
                            "SUNSET" to Color(0xFFFF5722),
                            "CHARCOAL" to Color(0xFF37474F),
                            "TEAL" to Color(0xFF009688)
                        ).forEach { (name, color) ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selectedTheme == name) 3.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedTheme = name }
                                    .testTag("theme_btn_$name")
                            )
                        }
                    }
                }

                SimpleWalletTextField(
                    value = rawLimit,
                    onValueChange = { rawLimit = it },
                    label = "Monthly Transaction Limit ($)",
                    placeholder = "15000",
                    keyboardType = KeyboardType.Number,
                    testTag = "input_new_card_limit"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limitAmt = rawLimit.toDoubleOrNull() ?: 10000.0
                    if (viewModel.addCard(rawCardNo, holder, rawExpiry, selectedBrand, selectedTheme, limitAmt)) {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("add_card_submit_btn")
            ) {
                Text("Link Card Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
