package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)

    // Payment Cards
    @Query("SELECT * FROM payment_cards ORDER BY isDefault DESC, id ASC")
    fun getAllCards(): Flow<List<PaymentCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: PaymentCard)

    @Delete
    suspend fun deleteCard(card: PaymentCard)

    @Query("UPDATE payment_cards SET isDefault = 0")
    suspend fun clearDefaultCards()

    @androidx.room.Transaction
    suspend fun setDefaultCard(cardId: Int) {
        clearDefaultCards()
        setCardAsDefault(cardId)
    }

    @Query("UPDATE payment_cards SET isDefault = 1 WHERE id = :cardId")
    suspend fun setCardAsDefault(cardId: Int)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE currency = :currency ORDER BY timestamp DESC")
    fun getTransactionsByCurrency(currency: String): Flow<List<Transaction>>

    // Recipients
    @Query("SELECT * FROM recipients ORDER BY name ASC")
    fun getAllRecipients(): Flow<List<Recipient>>

    @Query("SELECT * FROM recipients WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteRecipients(): Flow<List<Recipient>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipient(recipient: Recipient)

    @Delete
    suspend fun deleteRecipient(recipient: Recipient)
}
