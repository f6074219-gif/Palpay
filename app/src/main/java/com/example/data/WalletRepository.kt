package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import android.util.Log

class WalletRepository(private val walletDao: WalletDao) {

    val userProfile: Flow<UserProfile?> = walletDao.getUserProfile()
    val allCards: Flow<List<PaymentCard>> = walletDao.getAllCards()
    val allTransactions: Flow<List<Transaction>> = walletDao.getAllTransactions()
    val allRecipients: Flow<List<Recipient>> = walletDao.getAllRecipients()
    val favoriteRecipients: Flow<List<Recipient>> = walletDao.getFavoriteRecipients()

    suspend fun insertUserProfile(profile: UserProfile) = walletDao.insertUserProfile(profile)
    suspend fun updateUserProfile(profile: UserProfile) = walletDao.updateUserProfile(profile)

    suspend fun insertCard(card: PaymentCard) = walletDao.insertCard(card)
    suspend fun deleteCard(card: PaymentCard) = walletDao.deleteCard(card)
    suspend fun setDefaultCard(cardId: Int) = walletDao.setDefaultCard(cardId)

    suspend fun insertTransaction(transaction: Transaction) = walletDao.insertTransaction(transaction)

    suspend fun insertRecipient(recipient: Recipient) = walletDao.insertRecipient(recipient)
    suspend fun deleteRecipient(recipient: Recipient) = walletDao.deleteRecipient(recipient)

    // Pre-populate database with high-quality default data for instant polished experience
    suspend fun checkAndPrepopulate() {
        val currentProfile = walletDao.getUserProfile().firstOrNull()
        if (currentProfile == null) {
            Log.d("WalletRepository", "Seeding default data into database...")
            
            // Seed User Profile
            val defaultProfile = UserProfile(
                id = 1,
                name = "Alex Mercer",
                email = "alex.mercer@palpay.com",
                phoneNumber = "+1 (555) 382-9921",
                balanceUSD = 5280.45,
                balanceEUR = 1420.50,
                balanceGBP = 840.00,
                pinCode = "1234",
                pinEnabled = true,
                profileImage = ""
            )
            walletDao.insertUserProfile(defaultProfile)

            // Seed Cards
            val card1 = PaymentCard(
                cardNumber = "•••• •••• •••• 4829",
                holderName = "ALEX MERCER",
                expiryDate = "12/29",
                cardType = "VISA",
                cardTheme = "INDIGO",
                isDefault = true,
                limit = 15000.0
            )
            val card2 = PaymentCard(
                cardNumber = "•••• •••• •••• 9021",
                holderName = "ALEX MERCER",
                expiryDate = "08/28",
                cardType = "MASTERCARD",
                cardTheme = "SUNSET",
                isDefault = false,
                limit = 8000.0
            )
            val card3 = PaymentCard(
                cardNumber = "•••• •••• •••• 1152",
                holderName = "ALEX MERCER",
                expiryDate = "04/31",
                cardType = "AMEX",
                cardTheme = "CHARCOAL",
                isDefault = false,
                limit = 25000.0
            )
            walletDao.insertCard(card1)
            walletDao.insertCard(card2)
            walletDao.insertCard(card3)

            // Seed Recipients
            val rec1 = Recipient(name = "Jane Cooper", email = "jane.cooper@example.com", phoneNumber = "+1 (555) 123-4567", avatarColor = 0xFF5C6BC0.toInt(), isFavorite = true)
            val rec2 = Recipient(name = "Cody Fisher", email = "cody.fisher@example.com", phoneNumber = "+1 (555) 987-6543", avatarColor = 0xFF26A69A.toInt(), isFavorite = true)
            val rec3 = Recipient(name = "Esther Howard", email = "esther.howard@example.com", phoneNumber = "+1 (555) 543-2109", avatarColor = 0xFFFF7043.toInt(), isFavorite = true)
            val rec4 = Recipient(name = "Ronald Richards", email = "ronald.richards@example.com", phoneNumber = "+1 (555) 789-0123", avatarColor = 0xFFAB47BC.toInt(), isFavorite = false)
            val rec5 = Recipient(name = "Devon Webb", email = "devon.webb@example.com", phoneNumber = "+1 (555) 234-5678", avatarColor = 0xFF26BC7E.toInt(), isFavorite = false)
            
            walletDao.insertRecipient(rec1)
            walletDao.insertRecipient(rec2)
            walletDao.insertRecipient(rec3)
            walletDao.insertRecipient(rec4)
            walletDao.insertRecipient(rec5)

            // Seed transactions
            val currTime = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L
            
            val t1 = Transaction(
                title = "Whole Foods Groceries",
                senderName = "Alex Mercer",
                receiverName = "Whole Foods",
                amount = -82.50,
                currency = "USD",
                timestamp = currTime - 2 * 60 * 60 * 1000L, // 2 hours ago
                status = "COMPLETED",
                type = "SENT",
                category = "Food",
                note = "Weekly groceries"
            )
            val t2 = Transaction(
                title = "Salary Payout",
                senderName = "PalPay Tech",
                receiverName = "Alex Mercer",
                amount = 2650.00,
                currency = "USD",
                timestamp = currTime - 1 * dayMs, // Yesterday
                status = "COMPLETED",
                type = "RECEIVED",
                category = "Salary",
                note = "Bi-weekly paycheck"
            )
            val t3 = Transaction(
                title = "Uber Ride",
                senderName = "Alex Mercer",
                receiverName = "Uber Technologies",
                amount = -24.40,
                currency = "USD",
                timestamp = currTime - 2 * dayMs,
                status = "COMPLETED",
                type = "SENT",
                category = "Shopping",
                note = "Downtown office ride"
            )
            val t4 = Transaction(
                title = "Rent Reimbursement",
                senderName = "Jane Cooper",
                receiverName = "Alex Mercer",
                amount = 450.00,
                currency = "USD",
                timestamp = currTime - 3 * dayMs,
                status = "COMPLETED",
                type = "RECEIVED",
                category = "Transfer",
                note = "Shared apartment utilities"
            )
            val t5 = Transaction(
                title = "Netflix Premium",
                senderName = "Alex Mercer",
                receiverName = "Netflix, Inc.",
                amount = -15.99,
                currency = "EUR",
                timestamp = currTime - 5 * dayMs,
                status = "COMPLETED",
                type = "SENT",
                category = "Shopping",
                note = "Monthly streaming package"
            )
            val t6 = Transaction(
                title = "Freelance UI Project",
                senderName = "Acme Corp Ltd.",
                receiverName = "Alex Mercer",
                amount = 890.00,
                currency = "EUR",
                timestamp = currTime - 7 * dayMs,
                status = "COMPLETED",
                type = "RECEIVED",
                category = "Salary",
                note = "Landing page design delivery"
            )
            val t7 = Transaction(
                title = "Starbucks Coffee",
                senderName = "Alex Mercer",
                receiverName = "Starbucks",
                amount = -6.75,
                currency = "GBP",
                timestamp = currTime - 9 * dayMs,
                status = "COMPLETED",
                type = "SENT",
                category = "Food",
                note = "Caramel Macchiato"
            )

            walletDao.insertTransaction(t1)
            walletDao.insertTransaction(t2)
            walletDao.insertTransaction(t3)
            walletDao.insertTransaction(t4)
            walletDao.insertTransaction(t5)
            walletDao.insertTransaction(t6)
            walletDao.insertTransaction(t7)
        }
    }
}
