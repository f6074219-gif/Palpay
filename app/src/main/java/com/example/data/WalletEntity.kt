package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val balanceUSD: Double,
    val balanceEUR: Double,
    val balanceGBP: Double,
    val pinCode: String = "1234",
    val pinEnabled: Boolean = false,
    val profileImage: String = ""
)

@Entity(tableName = "payment_cards")
data class PaymentCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardNumber: String,
    val holderName: String,
    val expiryDate: String,
    val cardType: String, // "VISA", "MASTERCARD", "AMEX"
    val cardTheme: String, // "INDIGO", "TEAL", "SUNSET", "CHARCOAL"
    val isDefault: Boolean,
    val limit: Double = 10000.0
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val senderName: String,
    val receiverName: String,
    val amount: Double,
    val currency: String, // "USD", "EUR", "GBP"
    val timestamp: Long,
    val status: String, // "COMPLETED", "PENDING", "FAILED"
    val type: String, // "SENT", "RECEIVED", "DEPOSIT", "WITHDRAW"
    val category: String, // "Shopping", "Transfer", "Food", "Salary", "Investment", "Other"
    val note: String = ""
)

@Entity(tableName = "recipients")
data class Recipient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phoneNumber: String = "",
    val avatarColor: Int, // Hex value of color
    val isFavorite: Boolean = false
)
