package com.expertpos.app.data.repository

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.expertpos.app.data.dao.UserDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * AuthRepository - SQLite Version
 * Handles user authentication and registration
 */
class AuthRepository(private val context: Context) {
    
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val userDao = UserDao(dbHelper)

    // ===================================================================
    // AUTHENTICATION
    // ===================================================================
    
    /**
     * Login user by email and password
     * Returns User if successful, null if failed
     */
    suspend fun login(email: String, password: String): User? = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserByEmail(email)
            if (user != null && user.status == "active") {
                if (verifyPassword(password, user.password)) {
                    return@withContext user
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Login user by username and password
     */
    suspend fun loginByUsername(username: String, password: String): User? = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserByUsername(username) // Add this method to UserDao
            if (user != null && user.status == "active") {
                if (verifyPassword(password, user.password)) {
                    return@withContext user
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Check if user exists by email
     */
    suspend fun userExists(email: String): Boolean = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email) != null
    }

    // ===================================================================
    // REGISTRATION
    // ===================================================================
    
    /**
     * Register new user
     */
    suspend fun register(user: User): Long = withContext(Dispatchers.IO) {
        try {
            // Hash password before saving
            val userWithHashedPassword = user.copy(
                password = hashPassword(user.password),
                status = "active", // Default status
                createdAt = getCurrentTimestamp(),
                updatedAt = getCurrentTimestamp()
            )
            
            // Insert user and return ID
            userDao.insertUser(userWithHashedPassword)
        } catch (e: Exception) {
            -1L // Return -1 on error
        }
    }
    
    /**
     * Update user profile
     */
    suspend fun updateProfile(user: User): Int = withContext(Dispatchers.IO) {
        try {
            // If password changed, hash it
            val finalUser = if (user.password.isNotEmpty() && !user.password.startsWith("salt:")) {
                user.copy(password = hashPassword(user.password))
            } else {
                user
            }
            
            userDao.updateUser(finalUser)
        } catch (e: Exception) {
            0
        }
    }

    // ===================================================================
    // PASSWORD MANAGEMENT
    // ===================================================================
    
    /**
     * Change user password
     */
    suspend fun changePassword(userId: Long, oldPassword: String, newPassword: String): Boolean = 
        withContext(Dispatchers.IO) {
            try {
                val user = userDao.getUserById(userId.toInt())
                if (user != null && verifyPassword(oldPassword, user.password)) {
                    val updatedUser = user.copy(
                        password = hashPassword(newPassword),
                        updatedAt = getCurrentTimestamp()
                    )
                    userDao.updateUser(updatedUser) > 0
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }

    /**
     * Reset password (admin only)
     */
    suspend fun resetPassword(userId: Long, newPassword: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserById(userId.toInt())
            if (user != null) {
                val updatedUser = user.copy(
                    password = hashPassword(newPassword),
                    updatedAt = getCurrentTimestamp()
                )
                userDao.updateUser(updatedUser) > 0
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    // ===================================================================
    // USER FLOWS
    // ===================================================================
    
    /**
     * Get current user as Flow
     */
    fun getCurrentUser(sysNo: Int): Flow<User?> = flow {
        emit(null) // Initial null state
        userDao.getAllUsers(sysNo).collect { users ->
            // Return first active user or null
            val activeUser = users.firstOrNull { it.status == "active" }
            emit(activeUser)
        }
    }.flowOn(Dispatchers.IO)

    // ===================================================================
    // PRIVATE UTILITY METHODS
    // ===================================================================
    
    /**
     * Hash password with salt (SHA-256)
     */
    private fun hashPassword(password: String): String {
        val salt = SecureRandom().nextInt(100000).toString()
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest((password + salt).toByteArray())
        return "salt:$salt:${hash.joinToString("") { "%02x".format(it) }}"
    }
    
    /**
     * Verify password against stored hash
     */
    private fun verifyPassword(inputPassword: String, storedPassword: String): Boolean {
        if (!storedPassword.startsWith("salt:")) return false
        
        val parts = storedPassword.removePrefix("salt:").split(":", limit = 2)
        if (parts.size != 2) return false
        
        val salt = parts[0]
        val storedHash = parts[1]
        
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest((inputPassword + salt).toByteArray())
        val inputHash = hash.joinToString("") { "%02x".format(it) }
        
        return inputHash == storedHash
    }
    
    /**
     * Get current timestamp for SQLite
     */
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
    }

    // ===================================================================
    // TRANSACTION SAFE OPERATIONS
    // ===================================================================
    
    /**
     * Execute database transaction
     */
    suspend fun <T> executeTransaction(block: (SQLiteDatabase) -> T): T? = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        var result: T? = null
        
        db.beginTransaction()
        try {
            result = block(db)
            db.setTransactionSuccessful()
        } catch (e: Exception) {
            // Log error
            android.util.Log.e("AuthRepository", "Transaction failed", e)
        } finally {
            db.endTransaction()
        }
        
        result
    }

    // ===================================================================
    // CLEANUP
    // ===================================================================
    
    fun close() {
        userDao.close()
    }
}