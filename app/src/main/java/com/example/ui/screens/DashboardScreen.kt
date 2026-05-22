package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentCard
import com.example.data.Transaction
import com.example.ui.WalletViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: WalletViewModel,
    onNavigateToSend: () -> Unit,
    onNavigateToCards: () -> Unit,
    onNavigateToInsights: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allCards by viewModel.allCards.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val activeCurrency by viewModel.activeCurrency.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showExchangeDialog by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }

    val currencySymbol = when (activeCurrency) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }

    val activeBalance = when (activeCurrency) {
        "USD" -> userProfile?.balanceUSD ?: 0.0
        "EUR" -> userProfile?.balanceEUR ?: 0.0
        "GBP" -> userProfile?.balanceGBP ?: 0.0
        else -> 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("PalPay", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                    }
                },
                actions = {
                    // Profile Chip / Trigger
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { showProfileDialog = true }
                            .testTag("profile_avatar_trigger"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (userProfile?.name ?: "U").take(2).uppercase(),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Balance Header Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .drawBehind {
                            // Blurry blue-purple glow in the upper right
                            drawCircle(
                                color = Color(0x12D0BCFF), // `#D0BCFF` with about 7% opacity
                                radius = this.size.minDimension * 0.5f,
                                center = androidx.compose.ui.geometry.Offset(x = this.size.width * 0.95f, y = this.size.height * 0.1f)
                            )
                        }
                        .border(
                            1.dp,
                            Color(0x0DFFFFFF), // TransparentWhiteBorder 5%
                            RoundedCornerShape(32.dp)
                        )
                        .testTag("balance_header_card"),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface // `#1C1B1F`
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Balance",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8) // slate-400
                            )
                            // Verified Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color(0x1AD0BCFF))
                                    .border(
                                        1.dp,
                                        Color(0x33D0BCFF),
                                        RoundedCornerShape(100.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD0BCFF),
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Large Beautiful Balance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = currencySymbol,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 4.dp, end = 2.dp)
                            )
                            Text(
                                text = String.format("%,.2f", activeBalance),
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = (-0.5).sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Weekly Growth Column
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text(
                                    text = "WEEKLY GROWTH",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B), // slate-500
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "+4.2%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFA3E635) // lime/green
                                )
                            }

                            // Dynamic Switcher Controls
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x11FFFFFF))
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf("USD", "EUR", "GBP").forEach { curr ->
                                    val selected = activeCurrency == curr
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { viewModel.setActiveCurrency(curr) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("currency_tab_$curr"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = curr,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Action Buttons Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionShortcutItem(
                        icon = Icons.Default.Send,
                        label = "Send",
                        testTag = "action_btn_send",
                        isPrimary = true,
                        onClick = onNavigateToSend
                    )
                    ActionShortcutItem(
                        icon = Icons.Default.CallReceived,
                        label = "Request",
                        testTag = "action_btn_request",
                        onClick = onNavigateToSend
                    )
                    ActionShortcutItem(
                        icon = Icons.Default.ArrowUpward,
                        label = "Deposit",
                        testTag = "action_btn_deposit",
                        onClick = { showDepositDialog = true }
                    )
                    ActionShortcutItem(
                        icon = Icons.Default.ArrowDownward,
                        label = "Withdraw",
                        testTag = "action_btn_withdraw",
                        onClick = { showWithdrawDialog = true }
                    )
                    ActionShortcutItem(
                        icon = Icons.Default.SwapHoriz,
                        label = "Convert",
                        testTag = "action_btn_convert",
                        onClick = { showExchangeDialog = true }
                    )
                }
            }

            // 3. Linked Cards Section Quick Carousel
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Funding Cards",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = onNavigateToCards,
                            modifier = Modifier.testTag("action_see_all_cards")
                        ) {
                            Text("See All")
                        }
                    }

                    if (allCards.isEmpty()) {
                        Card(
                            onClick = onNavigateToCards,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Link credit or debit card", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(allCards) { card ->
                                Box(
                                    modifier = Modifier
                                        .width(280.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    CardGraphic(card = card, onClick = onNavigateToCards)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Recent Transactions Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(
                        onClick = onNavigateToInsights,
                        modifier = Modifier.testTag("action_see_all_insights")
                    ) {
                        Text("Analytics")
                    }
                }
            }

            // 5. Recent Transactions List
            val filteredTxs = allTransactions.filter { it.currency == activeCurrency }
            if (filteredTxs.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No transactions in $activeCurrency yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredTxs.take(10)) { tx ->
                    TransactionRow(transaction = tx) {
                        selectedTransaction = tx
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // --- MODALS AND FLOATING DIALOGS ---

    // 1. Transaction Success/Failure display
    val transactionState by viewModel.transactionStatus.collectAsState()
    TransactionStatusDialog(
        status = transactionState,
        onDismiss = { viewModel.clearTransactionStatus() }
    )

    // 2. Profile Bottomsheet Dialog (Customized View)
    if (showProfileDialog) {
        ProfileEditDialog(
            viewModel = viewModel,
            onDismiss = { showProfileDialog = false }
        )
    }

    // 3. Deposit Money Popup Dialog
    if (showDepositDialog) {
        DepositMoneyDialog(
            viewModel = viewModel,
            cards = allCards,
            currency = activeCurrency,
            onDismiss = { showDepositDialog = false }
        )
    }

    // 4. Withdraw Money Popup Dialog
    if (showWithdrawDialog) {
        WithdrawMoneyDialog(
            viewModel = viewModel,
            cards = allCards,
            currency = activeCurrency,
            onDismiss = { showWithdrawDialog = false }
        )
    }

    // 5. Currency Exchange Dialog
    if (showExchangeDialog) {
        CurrencyExchangeDialog(
            viewModel = viewModel,
            onDismiss = { showExchangeDialog = false }
        )
    }

    // 6. Transaction Details Dialog
    selectedTransaction?.let { tx ->
        TransactionDetailsDialog(transaction = tx, onDismiss = { selectedTransaction = null })
    }
}

// Shortcut Actions
@Composable
fun ActionShortcutItem(
    icon: ImageVector,
    label: String,
    testTag: String,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
            .testTag(testTag)
    ) {
        val shape = RoundedCornerShape(16.dp)
        val boxModifier = if (isPrimary) {
            Modifier
                .size(56.dp)
                .background(MaterialTheme.colorScheme.primary, shape)
        } else {
            Modifier
                .size(56.dp)
                .background(MaterialTheme.colorScheme.surface, shape)
                .border(1.dp, Color(0x0DFFFFFF), shape)
        }
        Box(
            modifier = boxModifier,
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1) // slate-300
        )
    }
}

// Single Transaction Row Item
@Composable
fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val txSymbol = when (transaction.currency) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }

    val iconPair = getCategoryIconAndColor(transaction.category, transaction.amount >= 0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
            .testTag("transaction_row_${transaction.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(iconPair.second, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconPair.first,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = transaction.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.getDefault()).format(Date(transaction.timestamp)),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            val amountFormatted = String.format("%,.2f", Math.abs(transaction.amount))
            val isPositive = transaction.amount >= 0.0

            Text(
                text = "${if (isPositive) "+" else "-"}$txSymbol$amountFormatted",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isPositive) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
            )

            // Status chip for pending item
            if (transaction.status == "PENDING") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFB300).copy(alpha = 0.2f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PENDING",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF8F00)
                    )
                }
            }
        }
    }
}

fun getCategoryIconAndColor(category: String, isCredit: Boolean): Pair<ImageVector, Color> {
    return when (category.lowercase()) {
        "food" -> Pair(Icons.Default.Restaurant, Color(0xFFE57373))
        "salary", "income" -> Pair(Icons.Default.AccountBalanceWallet, Color(0xFF66BB6A))
        "shopping" -> Pair(Icons.Default.ShoppingCart, Color(0xFF9575CD))
        "transfer" -> Pair(if (isCredit) Icons.Default.CallReceived else Icons.Default.Send, Color(0xFF4FC3F7))
        "investment" -> Pair(Icons.Default.TrendingUp, Color(0xFF26A69A))
        else -> Pair(Icons.Default.Receipt, Color(0xFF90A4AE))
    }
}

// User Profile Editing Dialog (Nice modular touch!)
@Composable
fun ProfileEditDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var name by remember { mutableStateOf(userProfile?.name ?: "") }
    var email by remember { mutableStateOf(userProfile?.email ?: "") }
    var phone by remember { mutableStateOf(userProfile?.phoneNumber ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("My Profile Card", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                // Large Avatar preview
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(2).uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                SimpleWalletTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full Name",
                    testTag = "profile_edit_name_input"
                )
                SimpleWalletTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    testTag = "profile_edit_email_input"
                )
                SimpleWalletTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone Number",
                    testTag = "profile_edit_phone_input"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.updateProfileInfo(name, email, phone)
                    onDismiss()
                },
                modifier = Modifier.testTag("profile_save_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Deposit Money popup Dialog
@Composable
fun DepositMoneyDialog(
    viewModel: WalletViewModel,
    cards: List<PaymentCard>,
    currency: String,
    onDismiss: () -> Unit
) {
    if (cards.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("No Cards Linked") },
            text = { Text("You must first link a credit or debit card to deposit money into your balance accounts.") },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("OK")
                }
            }
        )
        return
    }

    var amountStr by remember { mutableStateOf("") }
    var selectedOffset by remember { mutableIntStateOf(0) }
    val selectedCard = cards[selectedOffset]

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deposit Money", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Select linked funding card:")

                // Quick selector for cards
                ScrollableTabRow(
                    selectedTabIndex = selectedOffset,
                    edgePadding = 0.dp,
                    indicator = {}
                ) {
                    cards.forEachIndexed { idx, card ->
                        Tab(
                            selected = idx == selectedOffset,
                            onClick = { selectedOffset = idx },
                            text = { Text("${card.cardType} *${card.cardNumber.takeLast(4)}") }
                        )
                    }
                }

                SimpleWalletTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = "Deposit Amount",
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    trailingIcon = { Text(currency, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                    testTag = "deposit_amount_input"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (viewModel.depositFromCard(amt, currency, selectedCard)) {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("deposit_confirm_button")
            ) {
                Text("Confirm Deposit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Withdraw Money popup Dialog
@Composable
fun WithdrawMoneyDialog(
    viewModel: WalletViewModel,
    cards: List<PaymentCard>,
    currency: String,
    onDismiss: () -> Unit
) {
    if (cards.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("No Cards Linked") },
            text = { Text("You must first link a payment card to withdraw balances to.") },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("OK")
                }
            }
        )
        return
    }

    var amountStr by remember { mutableStateOf("") }
    var selectedOffset by remember { mutableIntStateOf(0) }
    val selectedCard = cards[selectedOffset]

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Withdraw Balance", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Select target card to transfer to:")

                // Quick selector for cards
                ScrollableTabRow(
                    selectedTabIndex = selectedOffset,
                    edgePadding = 0.dp,
                    indicator = {}
                ) {
                    cards.forEachIndexed { idx, card ->
                        Tab(
                            selected = idx == selectedOffset,
                            onClick = { selectedOffset = idx },
                            text = { Text("${card.cardType} *${card.cardNumber.takeLast(4)}") }
                        )
                    }
                }

                SimpleWalletTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = "Withdrawal Amount",
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    trailingIcon = { Text(currency, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                    testTag = "withdraw_amount_input"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (viewModel.withdrawToCard(amt, currency, selectedCard)) {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("withdraw_confirm_button")
            ) {
                Text("Withdraw Funds")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Multi-currency Converter Dialog (Awesome Premium Utility!)
@Composable
fun CurrencyExchangeDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var amountStr by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("EUR") }

    val mockRatesText = when {
        fromCurrency == "USD" && toCurrency == "EUR" -> "1 USD = 0.92 EUR"
        fromCurrency == "USD" && toCurrency == "GBP" -> "1 USD = 0.78 GBP"
        fromCurrency == "EUR" && toCurrency == "USD" -> "1 EUR = 1.09 USD"
        fromCurrency == "EUR" && toCurrency == "GBP" -> "1 EUR = 0.85 GBP"
        fromCurrency == "GBP" && toCurrency == "USD" -> "1 GBP = 1.28 USD"
        fromCurrency == "GBP" && toCurrency == "EUR" -> "1 GBP = 1.18 EUR"
        else -> "1 : 1 Rate"
    }

    val availableFromBalance = when (fromCurrency) {
        "USD" -> userProfile?.balanceUSD ?: 0.0
        "EUR" -> userProfile?.balanceEUR ?: 0.0
        "GBP" -> userProfile?.balanceGBP ?: 0.0
        else -> 0.0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Convert Balance", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Convert funds instantly between your balance holding accounts securely.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("From Currency", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        ScrollableTabRow(
                            selectedTabIndex = listOf("USD", "EUR", "GBP").indexOf(fromCurrency),
                            edgePadding = 0.dp,
                            indicator = {}
                        ) {
                            listOf("USD", "EUR", "GBP").forEach { c ->
                                Tab(selected = fromCurrency == c, onClick = { fromCurrency = c }, text = { Text(c) })
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("To Currency", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        ScrollableTabRow(
                            selectedTabIndex = listOf("USD", "EUR", "GBP").indexOf(toCurrency),
                            edgePadding = 0.dp,
                            indicator = {}
                        ) {
                            listOf("USD", "EUR", "GBP").forEach { c ->
                                Tab(selected = toCurrency == c, onClick = { if (c != fromCurrency) toCurrency = c }, text = { Text(c) })
                            }
                        }
                    }
                }

                Text(
                    text = "Available Balance: ${String.format("%.2f", availableFromBalance)} $fromCurrency",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                SimpleWalletTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = "Exchange Amount",
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    trailingIcon = { Text(fromCurrency, fontWeight = FontWeight.Bold) },
                    testTag = "exchange_amount_input"
                )

                Text(
                    text = "Live Exchange Rate estimation: $mockRatesText",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (viewModel.convertBalances(amt, fromCurrency, toCurrency)) {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("exchange_confirm_button")
            ) {
                Text("Convert Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Transaction Detail Dialog Popup
@Composable
fun TransactionDetailsDialog(
    transaction: Transaction,
    onDismiss: () -> Unit
) {
    val dateStr = SimpleDateFormat("EEEE, MMMM dd, yyyy • hh:mm:ss a", Locale.getDefault()).format(Date(transaction.timestamp))
    val txSymbol = when (transaction.currency) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }
    val isCredit = transaction.amount >= 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Transaction Receipt",
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                // Giant balance display
                Text(
                    text = "${if (isCredit) "+" else "-"}$txSymbol${String.format("%.2f", Math.abs(transaction.amount))}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCredit) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                )

                // Status chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (transaction.status) {
                                "PENDING" -> Color(0xFFFFB300).copy(alpha = 0.2f)
                                "COMPLETED" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                else -> Color(0xFFE50914).copy(alpha = 0.2f)
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = transaction.status,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = when (transaction.status) {
                            "PENDING" -> Color(0xFFD84315)
                            "COMPLETED" -> Color(0xFF2E7D32)
                            else -> Color(0xFFC62828)
                        }
                    )
                }

                Divider()

                // Receipt Fields table style
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ReceiptFieldRow(label = "Title", value = transaction.title)
                    ReceiptFieldRow(label = "Sender", value = transaction.senderName)
                    ReceiptFieldRow(label = "Recipient", value = transaction.receiverName)
                    ReceiptFieldRow(label = "Timestamp", value = dateStr)
                    ReceiptFieldRow(label = "Category", value = transaction.category)
                    if (transaction.note.isNotBlank()) {
                        ReceiptFieldRow(label = "Transfer Note", value = transaction.note)
                    }
                    ReceiptFieldRow(label = "Id Ref", value = "REF-${100000 + transaction.id}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close Receipt")
            }
        }
    )
}

@Composable
fun ReceiptFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
