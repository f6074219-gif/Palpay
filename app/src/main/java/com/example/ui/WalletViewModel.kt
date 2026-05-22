package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WalletViewModel(
    application: Application,
    private val repository: WalletRepository
) : AndroidViewModel(application) {

    // Main Flows
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCards: StateFlow<List<PaymentCard>> = repository.allCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecipients: StateFlow<List<Recipient>> = repository.allRecipients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States for Forms
    private val _transactionStatus = MutableStateFlow<String?>(null)
    val transactionStatus: StateFlow<String?> = _transactionStatus.asStateFlow()

    private val _activeCurrency = MutableStateFlow("USD")
    val activeCurrency: StateFlow<String> = _activeCurrency.asStateFlow()

    init {
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    fun setActiveCurrency(currency: String) {
        _activeCurrency.value = currency
    }

    fun clearTransactionStatus() {
        _transactionStatus.value = null
    }

    // Exchange Rates (Static for Mock conversion accuracy)
    // 1 USD based
    private val exchangeRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.78
    )

    fun convertCurrencyValue(amount: Double, from: String, to: String): Double {
        val rateFrom = exchangeRates[from] ?: 1.0
        val rateTo = exchangeRates[to] ?: 1.0
        // Convert to USD first, then to target
        val amountInUSD = amount / rateFrom
        return amountInUSD * rateTo
    }

    fun convertBalances(amount: Double, from: String, to: String): Boolean {
        val profile = userProfile.value ?: return false
        
        val sourceBalance = when (from) {
            "USD" -> profile.balanceUSD
            "EUR" -> profile.balanceEUR
            "GBP" -> profile.balanceGBP
            else -> 0.0
        }

        if (sourceBalance < amount) {
            _transactionStatus.value = "ERROR: Insufficient $from balance."
            return false
        }

        val convertedAmount = convertCurrencyValue(amount, from, to)

        val updatedProfile = when (from) {
            "USD" -> {
                when (to) {
                    "EUR" -> profile.copy(balanceUSD = profile.balanceUSD - amount, balanceEUR = profile.balanceEUR + convertedAmount)
                    "GBP" -> profile.copy(balanceUSD = profile.balanceUSD - amount, balanceGBP = profile.balanceGBP + convertedAmount)
                    else -> profile
                }
            }
            "EUR" -> {
                when (to) {
                    "USD" -> profile.copy(balanceEUR = profile.balanceEUR - amount, balanceUSD = profile.balanceUSD + convertedAmount)
                    "GBP" -> profile.copy(balanceEUR = profile.balanceEUR - amount, balanceGBP = profile.balanceGBP + convertedAmount)
                    else -> profile
                }
            }
            "GBP" -> {
                when (to) {
                    "USD" -> profile.copy(balanceGBP = profile.balanceGBP - amount, balanceUSD = profile.balanceUSD + convertedAmount)
                    "EUR" -> profile.copy(balanceGBP = profile.balanceGBP - amount, balanceEUR = profile.balanceEUR + convertedAmount)
                    else -> profile
                }
            }
            else -> profile
        }

        viewModelScope.launch {
            repository.updateUserProfile(updatedProfile)
            repository.insertTransaction(
                Transaction(
                    title = "Currency Exchange",
                    senderName = "Alex Mercer",
                    receiverName = "Alex Mercer",
                    amount = -amount,
                    currency = from,
                    timestamp = System.currentTimeMillis(),
                    status = "COMPLETED",
                    type = "WITHDRAW",
                    category = "Investment",
                    note = "Exchanged $amount $from to ${String.format("%.2f", convertedAmount)} $to"
                )
            )
            repository.insertTransaction(
                Transaction(
                    title = "Currency Exchange Credit",
                    senderName = "Alex Mercer",
                    receiverName = "Alex Mercer",
                    amount = convertedAmount,
                    currency = to,
                    timestamp = System.currentTimeMillis(),
                    status = "COMPLETED",
                    type = "DEPOSIT",
                    category = "Investment",
                    note = "Exchanged $amount $from to ${String.format("%.2f", convertedAmount)} $to"
                )
            )
            _transactionStatus.value = "SUCCESS: Converted $amount $from to ${String.format("%.2f", convertedAmount)} $to successfully."
        }
        return true
    }

    // Send Money
    fun sendMoney(recipientName: String, recipientEmail: String, amount: Double, currency: String, note: String): Boolean {
        if (amount <= 0.0) {
            _transactionStatus.value = "ERROR: Amount must be greater than 0."
            return false
        }
        val profile = userProfile.value ?: return false
        val balance = when (currency) {
            "USD" -> profile.balanceUSD
            "EUR" -> profile.balanceEUR
            "GBP" -> profile.balanceGBP
            else -> 0.0
        }

        if (balance < amount) {
            _transactionStatus.value = "ERROR: Insufficient balance in $currency."
            return false
        }

        // Deduct balance
        val updatedProfile = when (currency) {
            "USD" -> profile.copy(balanceUSD = balance - amount)
            "EUR" -> profile.copy(balanceEUR = balance - amount)
            "GBP" -> profile.copy(balanceGBP = balance - amount)
            else -> profile
        }

        viewModelScope.launch {
            repository.updateUserProfile(updatedProfile)
            
            // Record Transaction
            val tx = Transaction(
                title = "Sent to $recipientName",
                senderName = profile.name,
                receiverName = recipientName,
                amount = -amount,
                currency = currency,
                timestamp = System.currentTimeMillis(),
                status = "COMPLETED",
                type = "SENT",
                category = "Transfer",
                note = note.ifEmpty { "Transfer to friend" }
            )
            repository.insertTransaction(tx)

            // Auto add dynamically to recipients list if not exists
            val existing = repository.allRecipients.first().none { it.email.lowercase() == recipientEmail.lowercase() }
            if (existing) {
                repository.insertRecipient(
                    Recipient(
                        name = recipientName,
                        email = recipientEmail,
                        avatarColor = 0xFF1E88E5.toInt(),
                        isFavorite = false
                    )
                )
            }
            
            _transactionStatus.value = "SUCCESS: Money sent successfully to $recipientName."
        }
        return true
    }

    // Request Money
    fun requestMoney(senderName: String, senderEmail: String, amount: Double, currency: String, note: String): Boolean {
        if (amount <= 0.0) {
            _transactionStatus.value = "ERROR: Amount must be greater than 0."
            return false
        }
        viewModelScope.launch {
            val rx = Transaction(
                title = "Requested from $senderName",
                senderName = senderName,
                receiverName = "Alex Mercer",
                amount = amount,
                currency = currency,
                timestamp = System.currentTimeMillis(),
                status = "PENDING",
                type = "RECEIVED",
                category = "Transfer",
                note = note.ifEmpty { "Money request" }
            )
            repository.insertTransaction(rx)

            // Auto add to recipients as well
            val existing = repository.allRecipients.first().none { it.email.lowercase() == senderEmail.lowercase() }
            if (existing) {
                repository.insertRecipient(
                    Recipient(
                        name = senderName,
                        email = senderEmail,
                        avatarColor = 0xFFFFB300.toInt(),
                        isFavorite = false
                    )
                )
            }
            _transactionStatus.value = "SUCCESS: Payment request of ${String.format("%.2f", amount)} $currency sent to $senderName."
        }
        return true
    }

    // Add Funding Card
    fun addCard(number: String, holder: String, expiry: String, type: String, theme: String, limit: Double): Boolean {
        if (number.length < 16) {
            _transactionStatus.value = "ERROR: Invalid card number."
            return false
        }
        if (holder.trim().isEmpty()) {
            _transactionStatus.value = "ERROR: Holder name can't be empty."
            return false
        }
        if (expiry.trim().isEmpty()) {
            _transactionStatus.value = "ERROR: Expiry can't be empty."
            return false
        }

        val formattedCardNum = "•••• •••• •••• " + number.takeLast(4)

        viewModelScope.launch {
            val newCard = PaymentCard(
                cardNumber = formattedCardNum,
                holderName = holder.uppercase(),
                expiryDate = expiry,
                cardType = type,
                cardTheme = theme,
                isDefault = false,
                limit = limit
            )
            repository.insertCard(newCard)
            _transactionStatus.value = "SUCCESS: Linked card ending in ${number.takeLast(4)} successfully."
        }
        return true
    }

    fun removeCard(card: PaymentCard) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }

    fun setDefaultCard(cardId: Int) {
        viewModelScope.launch {
            repository.setDefaultCard(cardId)
        }
    }

    // Deposit money from a card
    fun depositFromCard(amount: Double, currency: String, card: PaymentCard): Boolean {
        if (amount <= 0.0) {
            _transactionStatus.value = "ERROR: Amount must be greater than 0."
            return false
        }
        if (card.limit < amount) {
            _transactionStatus.value = "ERROR: Transaction exceeds card limit of ${card.limit}."
            return false
        }
        
        val profile = userProfile.value ?: return false
        val updatedProfile = when (currency) {
            "USD" -> profile.copy(balanceUSD = profile.balanceUSD + amount)
            "EUR" -> profile.copy(balanceEUR = profile.balanceEUR + amount)
            "GBP" -> profile.copy(balanceGBP = profile.balanceGBP + amount)
            else -> profile
        }

        viewModelScope.launch {
            repository.updateUserProfile(updatedProfile)
            repository.insertTransaction(
                Transaction(
                    title = "Deposit from Card",
                    senderName = card.cardNumber,
                    receiverName = profile.name,
                    amount = amount,
                    currency = currency,
                    timestamp = System.currentTimeMillis(),
                    status = "COMPLETED",
                    type = "DEPOSIT",
                    category = "Other",
                    note = "Loaded via linked card *${card.cardNumber.takeLast(4)}"
                )
            )
            _transactionStatus.value = "SUCCESS: Loaded ${String.format("%.2f", amount)} $currency from selected card."
        }
        return true
    }

    // Withdraw money to card
    fun withdrawToCard(amount: Double, currency: String, card: PaymentCard): Boolean {
        if (amount <= 0.0) {
            _transactionStatus.value = "ERROR: Amount must be greater than 0."
            return false
        }
        val profile = userProfile.value ?: return false
        val balance = when (currency) {
            "USD" -> profile.balanceUSD
            "EUR" -> profile.balanceEUR
            "GBP" -> profile.balanceGBP
            else -> 0.0
        }

        if (balance < amount) {
            _transactionStatus.value = "ERROR: Insufficient balance in $currency to withdraw."
            return false
        }

        val updatedProfile = when (currency) {
            "USD" -> profile.copy(balanceUSD = balance - amount)
            "EUR" -> profile.copy(balanceEUR = balance - amount)
            "GBP" -> profile.copy(balanceGBP = balance - amount)
            else -> profile
        }

        viewModelScope.launch {
            repository.updateUserProfile(updatedProfile)
            repository.insertTransaction(
                Transaction(
                    title = "Withdraw to Card",
                    senderName = profile.name,
                    receiverName = card.cardNumber,
                    amount = -amount,
                    currency = currency,
                    timestamp = System.currentTimeMillis(),
                    status = "COMPLETED",
                    type = "WITHDRAW",
                    category = "Other",
                    note = "Withdrew to card *${card.cardNumber.takeLast(4)}"
                )
            )
            _transactionStatus.value = "SUCCESS: Transferred ${String.format("%.2f", amount)} $currency to payment card."
        }
        return true
    }

    // Toggle contact favorite
    fun toggleFavoriteRecipient(recipient: Recipient) {
        viewModelScope.launch {
            repository.insertRecipient(recipient.copy(isFavorite = !recipient.isFavorite))
        }
    }

    // Add Contact
    fun addRecipientContact(name: String, email: String, phone: String): Boolean {
        if (name.isBlank() || email.isBlank()) {
            _transactionStatus.value = "ERROR: Name and email are required fields."
            return false
        }
        viewModelScope.launch {
            // Pick a beautiful pastel color
            val pastelColors = listOf(0xFF5C6BC0, 0xFF26A69A, 0xFFFF7043, 0xFFAB47BC, 0xFF26BC7E, 0xFFEC407A, 0xFF42A5F5)
            val randomColor = pastelColors.random()
            
            repository.insertRecipient(
                Recipient(
                    name = name,
                    email = email,
                    phoneNumber = phone,
                    avatarColor = randomColor.toInt(),
                    isFavorite = true
                )
            )
            _transactionStatus.value = "SUCCESS: Recipient contact '$name' added successfully."
        }
        return true
    }

    // Delete Contact
    fun deleteRecipientContact(recipient: Recipient) {
        viewModelScope.launch {
            repository.deleteRecipient(recipient)
        }
    }

    // Update Profile Information
    fun updateProfileInfo(name: String, email: String, phone: String) {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            repository.updateUserProfile(
                profile.copy(name = name, email = email, phoneNumber = phone)
            )
            _transactionStatus.value = "SUCCESS: Profile updated successfully."
        }
    }
}

class WalletViewModelFactory(
    private val application: Application,
    private val repository: WalletRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WalletViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WalletViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
