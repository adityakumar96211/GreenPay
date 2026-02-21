package com.example.greenpay.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greenpay.data.model.RewardCode
import com.example.greenpay.data.model.Transaction
import com.example.greenpay.data.model.User
import com.example.greenpay.data.repository.FirebaseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _userData = MutableLiveData<User?>()
    val userData: LiveData<User?> = _userData

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _leaderboard = MutableLiveData<List<User>>(emptyList())
    val leaderboard: LiveData<List<User>> = _leaderboard

    private val _generatedCode = MutableLiveData<RewardCode?>()
    val generatedCode: LiveData<RewardCode?> = _generatedCode

    private val _opStatus = MutableLiveData<OpStatus>(OpStatus.Idle)
    val opStatus: LiveData<OpStatus> = _opStatus

    sealed class OpStatus {
        object Idle : OpStatus()
        object Loading : OpStatus()
        data class Success(val message: String) : OpStatus()
        data class Error(val message: String) : OpStatus()
    }

    fun fetchUserData() {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _userData.value = repository.getUserData(uid)
        }
    }

    fun updateProfile(name: String, phone: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        _opStatus.value = OpStatus.Loading
        viewModelScope.launch {
            try {
                repository.updateUserProfile(uid, name, phone)
                _opStatus.value = OpStatus.Success("Profile updated successfully!")
                fetchUserData()
            } catch (e: Exception) {
                _opStatus.value = OpStatus.Error(e.message ?: "Failed to update profile")
            }
        }
    }

    fun resetOpStatus() {
        _opStatus.value = OpStatus.Idle
    }

    fun fetchTransactions() {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            _transactions.value = repository.getTransactionHistory(uid)
        }
    }

    fun fetchLeaderboard() {
        _opStatus.value = OpStatus.Loading
        viewModelScope.launch {
            try {
                val users = repository.getAllUsersForLeaderboard()
                _leaderboard.postValue(users)
                _opStatus.value = OpStatus.Idle
            } catch (e: Exception) {
                _opStatus.value = OpStatus.Error(e.message ?: "Failed to fetch leaderboard")
            }
        }
    }

    fun simulateDeposit(wasteType: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        _opStatus.value = OpStatus.Loading
        viewModelScope.launch {
            try {
                val code = repository.getRandomUnusedCode(uid)
                if (code != null) {
                    _generatedCode.value = code
                    _opStatus.value = OpStatus.Success("Code generated")
                } else {
                    _opStatus.value = OpStatus.Error("No codes available. Please contact support.")
                }
            } catch (e: Exception) {
                _opStatus.value = OpStatus.Error(e.message ?: "Failed to generate code")
            }
        }
    }

    fun redeemCode(code: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        if (code.isEmpty()) return
        
        _opStatus.value = OpStatus.Loading
        viewModelScope.launch {
            try {
                // Add 5 second delay for realistic transaction processing
                delay(5000)
                
                val result = repository.useRewardCode(code, uid)
                
                when {
                    result > 0 -> {
                        repository.addPoints(uid, result)
                        repository.saveTransaction(Transaction(
                            userId = uid,
                            code = code,
                            points = result,
                            wasteType = "Manual Entry"
                        ))
                        _opStatus.value = OpStatus.Success("Redeemed $result points!")
                        fetchUserData()
                        fetchTransactions()
                    }
                    result == -1 -> {
                        _opStatus.value = OpStatus.Error("Incorrect code. Please check and try again.")
                    }
                    result == -2 -> {
                        _opStatus.value = OpStatus.Error("This code has already been redeemed.")
                    }
                    else -> {
                        _opStatus.value = OpStatus.Error("Invalid or already used code")
                    }
                }
            } catch (e: Exception) {
                _opStatus.value = OpStatus.Error(e.message ?: "Redemption failed")
            }
        }
    }
}