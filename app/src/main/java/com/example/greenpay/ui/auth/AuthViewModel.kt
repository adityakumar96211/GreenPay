package com.example.greenpay.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greenpay.data.model.User
import com.example.greenpay.data.repository.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        object Success : AuthState()
        object VerificationSent : AuthState()
        data class Error(val message: String) : AuthState()
    }

    fun register(name: String, email: String, phone: String, pass: String) {
        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: ""
                    val user = User(uid, name, email, phone)
                    viewModelScope.launch {
                        try {
                            repository.saveUser(user)
                            auth.currentUser?.sendEmailVerification()
                            _authState.value = AuthState.VerificationSent
                        } catch (e: Exception) {
                            _authState.value = AuthState.Error("Profile setup failed. Please try again.")
                        }
                    }
                } else {
                    val errorMsg = when ((task.exception as? FirebaseAuthException)?.errorCode) {
                        "ERROR_EMAIL_ALREADY_IN_USE" -> "Email is already registered"
                        "ERROR_INVALID_EMAIL" -> "Invalid email format"
                        "ERROR_WEAK_PASSWORD" -> "Password is too weak"
                        else -> "Registration failed. Please try again."
                    }
                    _authState.value = AuthState.Error(errorMsg)
                }
            }
    }

    fun login(email: String, pass: String) {
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null && user.isEmailVerified) {
                        _authState.value = AuthState.Success
                    } else {
                        auth.signOut()
                        _authState.value = AuthState.Error("Please verify your email first.")
                    }
                } else {
                    val errorMsg = when ((task.exception as? FirebaseAuthException)?.errorCode) {
                        "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
                        "ERROR_WRONG_PASSWORD" -> "Incorrect password. Please try again."
                        "ERROR_USER_NOT_FOUND" -> "No account found with this email."
                        "ERROR_USER_DISABLED" -> "This account has been disabled."
                        "ERROR_TOO_MANY_REQUESTS" -> "Too many failed attempts. Try again later."
                        "ERROR_INVALID_CREDENTIAL" -> "Invalid email or password."
                        else -> "Login failed. Check your connection or try again."
                    }
                    _authState.value = AuthState.Error(errorMsg)
                }
            }
    }

    fun signInWithGoogle(idToken: String) {
        _authState.value = AuthState.Loading
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val firebaseUser = task.result?.user
                viewModelScope.launch {
                    if (firebaseUser != null) {
                        val existingUser = repository.getUserData(firebaseUser.uid)
                        if (existingUser == null) {
                            val newUser = User(
                                uid = firebaseUser.uid,
                                name = firebaseUser.displayName ?: "Google User",
                                email = firebaseUser.email ?: "",
                                phone = firebaseUser.phoneNumber ?: ""
                            )
                            repository.saveUser(newUser)
                        }
                        _authState.value = AuthState.Success
                    }
                }
            } else {
                _authState.value = AuthState.Error("Google Sign-In failed. Try again.")
            }
        }
    }

    fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email)
    }
}