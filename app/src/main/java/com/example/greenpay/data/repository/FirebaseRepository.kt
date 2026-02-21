package com.example.greenpay.data.repository

import com.example.greenpay.data.model.RewardCode
import com.example.greenpay.data.model.Transaction
import com.example.greenpay.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference()
    private val userRef = db.child("users")
    private val rewardRef = db.child("rewardCodes")
    private val transRef = db.child("transactions")
    private val firestore = FirebaseFirestore.getInstance()

    fun getCurrentUser() = auth.currentUser

    suspend fun saveUser(user: User) {
        user.uid.let {
            userRef.child(it).setValue(user).await()
        }
    }

    suspend fun getUserData(uid: String): User? {
        return try {
            userRef.child(uid).get().await().getValue(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateUserProfile(uid: String, name: String, phone: String) {
        val updates = mapOf(
            "name" to name,
            "phone" to phone
        )
        userRef.child(uid).updateChildren(updates).await()
    }

    suspend fun getAllUsersForLeaderboard(): List<User> {
        return try {
            val snapshot = userRef.get().await()
            val users = mutableListOf<User>()
            for (child in snapshot.children) {
                val user = child.getValue(User::class.java)
                if (user != null) {
                    users.add(user)
                }
            }
            users.sortedByDescending { it.points }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addPoints(uid: String, points: Int) {
        val user = getUserData(uid) ?: return
        val newPoints = user.points + points
        val newDeposits = user.totalDeposits + 1
        userRef.child(uid).child("points").setValue(newPoints).await()
        userRef.child(uid).child("totalDeposits").setValue(newDeposits).await()
    }

    // Returns: points if success, -1 if incorrect, -2 if already used
    suspend fun useRewardCode(code: String, uid: String): Int {
        val snapshot = rewardRef.child(code).get().await()
        if (!snapshot.exists()) {
            return -1 // Incorrect Code
        }
        
        val reward = snapshot.getValue(RewardCode::class.java)
        if (reward != null) {
            if (reward.used) {
                return -2 // Already Used
            }
            // Success: Mark as used
            rewardRef.child(code).child("used").setValue(true).await()
            return reward.points
        }
        return -1
    }

    suspend fun saveTransaction(transaction: Transaction) {
        val key = transRef.child(transaction.userId).push().key ?: return
        transRef.child(transaction.userId).child(key).setValue(transaction).await()
        firestore.collection("transactions").document(key).set(transaction).await()
    }

    suspend fun getTransactionHistory(uid: String): List<Transaction> {
        return try {
            val snapshot = transRef.child(uid).get().await()
            val list = mutableListOf<Transaction>()
            for (child in snapshot.children) {
                child.getValue(Transaction::class.java)?.let { list.add(it) }
            }
            list.sortedByDescending { it.date }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getRandomUnusedCode(uid: String): RewardCode? {
        val snapshot = rewardRef.get().await()
        val codes = mutableListOf<RewardCode>()
        for (child in snapshot.children) {
            val reward = child.getValue(RewardCode::class.java)
            if (reward != null && !reward.used && reward.reservedBy == null) {
                codes.add(reward.copy(code = child.key ?: ""))
            }
        }
        if (codes.isEmpty()) return null
        
        val selected = codes.random()
        rewardRef.child(selected.code).child("reservedBy").setValue(uid).await()
        return selected
    }
}