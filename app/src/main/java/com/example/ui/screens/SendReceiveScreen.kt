package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Recipient
import com.example.ui.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendReceiveScreen(
    viewModel: WalletViewModel
) {
    val allRecipients by viewModel.allRecipients.collectAsState()
    val activeCurrency by viewModel.activeCurrency.collectAsState()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Send, 1 = Request, 2 = My QR

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transfer Money", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Elegant top tab row
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Send Funds", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Send, contentDescription = null) },
                    modifier = Modifier.testTag("transfer_tab_send")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Request Funds", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.CallReceived, contentDescription = null) },
                    modifier = Modifier.testTag("transfer_tab_request")
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("My Code", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                    modifier = Modifier.testTag("transfer_tab_qr")
                )
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                label = "TransferFormTransition"
            ) { targetTab ->
                when (targetTab) {
                    0 -> SendMoneyTab(viewModel = viewModel, recipients = allRecipients, baseCurrency = activeCurrency)
                    1 -> RequestMoneyTab(viewModel = viewModel, recipients = allRecipients, baseCurrency = activeCurrency)
                    else -> MyQRCodeTab(viewModel = viewModel)
                }
            }
        }
    }

    // Status alerts
    val status by viewModel.transactionStatus.collectAsState()
    TransactionStatusDialog(status = status, onDismiss = { viewModel.clearTransactionStatus() })
}

@Composable
fun SendMoneyTab(
    viewModel: WalletViewModel,
    recipients: List<Recipient>,
    baseCurrency: String
) {
    var recName by remember { mutableStateOf("") }
    var recEmail by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var currencySelected by remember { mutableStateOf(baseCurrency) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Select recent favorite or enter details:",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        // Contact Shortcuts list
        if (recipients.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recipients) { contact ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                recName = contact.name
                                recEmail = contact.email
                            }
                            .padding(4.dp)
                            .testTag("send_contact_shortcut_${contact.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color(contact.avatarColor), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.name.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.name.split(" ").firstOrNull() ?: "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Divider()
        }

        // Details Form
        SimpleWalletTextField(
            value = recName,
            onValueChange = { recName = it },
            label = "Recipient Full Name",
            placeholder = "e.g. Jane Cooper",
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            testTag = "send_name_input"
        )

        SimpleWalletTextField(
            value = recEmail,
            onValueChange = { recEmail = it },
            label = "Recipient Email or PalPay Username",
            placeholder = "e.g. jane.cooper@example.com",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            keyboardType = KeyboardType.Email,
            testTag = "send_email_input"
        )

        SimpleWalletTextField(
            value = amountStr,
            onValueChange = { amountStr = it },
            label = "Amount to Send",
            placeholder = "0.00",
            keyboardType = KeyboardType.Decimal,
            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
            testTag = "send_amount_input"
        )

        // Currency Selector Widget
        Column {
            Text("From Balance Currency HOLD:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("USD", "EUR", "GBP").forEach { curr ->
                    val sel = currencySelected == curr
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .clickable { currencySelected = curr }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = curr,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        SimpleWalletTextField(
            value = note,
            onValueChange = { note = it },
            label = "Note or reason (optional)",
            placeholder = "Dinner payment, freelance gift...",
            leadingIcon = { Icon(Icons.Default.Note, contentDescription = null) },
            testTag = "send_note_input"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val amt = amountStr.toDoubleOrNull() ?: 0.0
                if (viewModel.sendMoney(recName, recEmail, amt, currencySelected, note)) {
                    // Reset field
                    amountStr = ""
                    note = ""
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("send_money_submit_button")
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Funds Now", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun RequestMoneyTab(
    viewModel: WalletViewModel,
    recipients: List<Recipient>,
    baseCurrency: String
) {
    var senderName by remember { mutableStateOf("") }
    var senderEmail by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var currencySelected by remember { mutableStateOf(baseCurrency) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Request payment from a contact:",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        // Contact Shortcuts list
        if (recipients.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recipients) { contact ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                senderName = contact.name
                                senderEmail = contact.email
                            }
                            .padding(4.dp)
                            .testTag("request_contact_shortcut_${contact.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color(contact.avatarColor), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.name.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.name.split(" ").firstOrNull() ?: "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Divider()
        }

        // Details Form
        SimpleWalletTextField(
            value = senderName,
            onValueChange = { senderName = it },
            label = "Payer Full Name",
            placeholder = "e.g. Cody Fisher",
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            testTag = "request_name_input"
        )

        SimpleWalletTextField(
            value = senderEmail,
            onValueChange = { senderEmail = it },
            label = "Payer Email or Username",
            placeholder = "e.g. cody.fisher@example.com",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            keyboardType = KeyboardType.Email,
            testTag = "request_email_input"
        )

        SimpleWalletTextField(
            value = amountStr,
            onValueChange = { amountStr = it },
            label = "Request Amount",
            placeholder = "0.00",
            keyboardType = KeyboardType.Decimal,
            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
            testTag = "request_amount_input"
        )

        // Currency Selector
        Column {
            Text("Request Balance Currency:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("USD", "EUR", "GBP").forEach { curr ->
                    val sel = currencySelected == curr
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .clickable { currencySelected = curr }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = curr,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        SimpleWalletTextField(
            value = note,
            onValueChange = { note = it },
            label = "Invoice note / Request purpose",
            placeholder = "Pitch rent utilities, shared food cost...",
            leadingIcon = { Icon(Icons.Default.Note, contentDescription = null) },
            testTag = "request_note_input"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val amt = amountStr.toDoubleOrNull() ?: 0.0
                if (viewModel.requestMoney(senderName, senderEmail, amt, currencySelected, note)) {
                    amountStr = ""
                    note = ""
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("request_money_submit_button")
        ) {
            Icon(Icons.Default.CallReceived, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Inbound Request", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun MyQRCodeTab(
    viewModel: WalletViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("my_qr_card")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // User info header
                Text(
                    text = userProfile?.name ?: "Alex Mercer",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "@" + (userProfile?.name?.replace(" ", "")?.lowercase() ?: "alexmercer"),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = userProfile?.email ?: "alex.mercer@palpay.com",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Realistic banking QR Code Canvas block!
                Canvas(
                    modifier = Modifier
                        .size(220.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    val qrSize = size.width
                    // Outer square frame corners
                    val strokeW = 8f
                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(0f, 0f), size = Size(qrSize * 0.25f, qrSize * 0.25f))
                    drawRect(color = Color.White, topLeft = Offset(strokeW, strokeW), size = Size(qrSize * 0.25f - 2*strokeW, qrSize * 0.25f - 2*strokeW))
                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(2*strokeW, 2*strokeW), size = Size(qrSize * 0.25f - 4*strokeW, qrSize * 0.25f - 4*strokeW))

                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(0f, qrSize * 0.75f), size = Size(qrSize * 0.25f, qrSize * 0.25f))
                    drawRect(color = Color.White, topLeft = Offset(strokeW, qrSize * 0.75f + strokeW), size = Size(qrSize * 0.25f - 2*strokeW, qrSize * 0.25f - 2*strokeW))
                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(2*strokeW, qrSize * 0.75f + 2*strokeW), size = Size(qrSize * 0.25f - 4*strokeW, qrSize * 0.25f - 4*strokeW))

                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(qrSize * 0.75f, 0f), size = Size(qrSize * 0.25f, qrSize * 0.25f))
                    drawRect(color = Color.White, topLeft = Offset(qrSize * 0.75f + strokeW, strokeW), size = Size(qrSize * 0.25f - 2*strokeW, qrSize * 0.25f - 2*strokeW))
                    drawRect(color = Color(0xFF0D47A1), topLeft = Offset(qrSize * 0.75f + 2*strokeW, 2*strokeW), size = Size(qrSize * 0.25f - 4*strokeW, qrSize * 0.25f - 4*strokeW))

                    // Draw stylized payment dots
                    val dotGridSize = 14
                    val unit = qrSize / dotGridSize
                    (0 until dotGridSize).forEach { x ->
                        (0 until dotGridSize).forEach { y ->
                            // Avoid drawing dots over the corner squares to prevent collisions
                            val inTopLeft = x < 4 && y < 4
                            val inBottomLeft = x < 4 && y >= 10
                            val inTopRight = x >= 10 && y < 4
                            if (!inTopLeft && !inBottomLeft && !inTopRight) {
                                // Pseudorandom seeded generator matching the user's hash code!
                                val pseudorand = (x * 31 + y * 17 + (userProfile?.name?.hashCode() ?: 7)) % 3 == 0
                                if (pseudorand) {
                                    drawRect(
                                        color = if ((x + y) % 3 == 0) Color(0xFF1E88E5) else Color(0xFF263238),
                                        topLeft = Offset(x * unit + 2f, y * unit + 2f),
                                        size = Size(unit - 4f, unit - 4f)
                                    )
                                }
                            }
                        }
                    }

                    // Little glowing core secure shield in the middle!
                    drawCircle(Color(0xFF0D47A1), radius = 24f, center = Offset(qrSize / 2, qrSize / 2))
                    drawCircle(Color.White, radius = 20f, center = Offset(qrSize / 2, qrSize / 2))
                    drawCircle(Color(0xFF00C853), radius = 12f, center = Offset(qrSize / 2, qrSize / 2))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Scan secure code to complete immediate encrypted transaction.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
