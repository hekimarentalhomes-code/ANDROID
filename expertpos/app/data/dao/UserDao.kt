package com.expertpos.app.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * SQLite UserDao - Replacement for Room UserDao
 * ✅ COMPLETE WITH ALL AUTH METHODS
 */
class UserDao(private val dbHelper: POSDatabaseHelper) {
    
    // ===================================================================
    // READ OPERATIONS - EXISTING (KEEP AS IS)
    // ===================================================================
   
    fun getUserByEmail(email: String): User? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        return try {
            val query = "SELECT * FROM users WHERE email = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(email))
           
            if (cursor.moveToFirst()) {
                cursorToUser(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
   
    fun getUserById(userId: Int): User? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        return try {
            val query = "SELECT * FROM users WHERE user_id = ?"
            cursor = db.rawQuery(query, arrayOf(userId.toString()))
           
            if (cursor.moveToFirst()) {
                cursorToUser(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
   
    fun getAllUsers(sysNo: Int): Flow<List<User>> = flow {
        val users = mutableListOf<User>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        try {
            val query = "SELECT * FROM users WHERE sys_no = ? ORDER BY created_at DESC"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
           
            while (cursor.moveToNext()) {
                users.add(cursorToUser(cursor))
            }
            emit(users)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
   
    fun getAllUsers(): List<User> {
        val users = mutableListOf<User>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        try {
            cursor = db.rawQuery("SELECT * FROM users ORDER BY created_at DESC", null)
            while (cursor.moveToNext()) {
                users.add(cursorToUser(cursor))
            }
        } finally {
            cursor?.close()
        }
       
        return users
    }

    // ===================================================================
    // ✅ NEW: AUTHENTICATION METHODS (REQUIRED BY AuthRepository)
    // ===================================================================
    
    /**
     * Get user by username - REQUIRED BY AuthRepository
     */
    fun getUserByUsername(username: String): User? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        return try {
            val query = "SELECT * FROM users WHERE username = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(username))
           
            if (cursor.moveToFirst()) {
                cursorToUser(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /**
     * Get user by phone number
     */
    fun getUserByPhone(phone: String): User? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        return try {
            val query = "SELECT * FROM users WHERE phone = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(phone))
           
            if (cursor.moveToFirst()) {
                cursorToUser(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /**
     * Check if email exists
     */
    fun emailExists(email: String): Boolean {
        return getUserByEmail(email) != null
    }
    
    /**
     * Check if username exists
     */
    fun usernameExists(username: String): Boolean {
        return getUserByUsername(username) != null
    }
    
    /**
     * Get active users only
     */
    fun getActiveUsers(sysNo: Int): List<User> {
        val users = mutableListOf<User>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
       
        try {
            val query = "SELECT * FROM users WHERE sys_no = ? AND status = 'active' ORDER BY created_at DESC"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
           
            while (cursor.moveToNext()) {
                users.add(cursorToUser(cursor))
            }
        } finally {
            cursor?.close()
        }
       
        return users
    }

    // ===================================================================
    // WRITE OPERATIONS - EXISTING (KEEP AS IS)
    // ===================================================================
   
    fun insertUser(user: User): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "users",
            null,
            userToContentValues(user),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }
   
    fun updateUser(user: User): Int {
        val db = dbHelper.writableDatabase
        val values = userToContentValues(user)
        val whereClause = "user_id = ?"
        val whereArgs = arrayOf(user.id.toString())
       
        return db.update("users", values, whereClause, whereArgs)
    }
   
    fun deleteUserById(userId: Int): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "user_id = ?"
        val whereArgs = arrayOf(userId.toString())
       
        return db.delete("users", whereClause, whereArgs)
    }
   
    fun deleteUser(user: User): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "user_id = ?"
        val whereArgs = arrayOf(user.id.toString())
       
        return db.delete("users", whereClause, whereArgs)
    }
    
    // ===================================================================
    // ✅ NEW: USER MANAGEMENT METHODS
    // ===================================================================
    
    /**
     * Activate/Deactivate user
     */
    fun setUserStatus(userId: Int, status: String): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("status", status)
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "user_id = ?"
        val whereArgs = arrayOf(userId.toString())
        
        return db.update("users", values, whereClause, whereArgs)
    }
    
    /**
     * Update last login time
     */
    fun updateLastLogin(userId: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("last_login", getCurrentTimestamp())
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "user_id = ?"
        val whereArgs = arrayOf(userId.toString())
        
        return db.update("users", values, whereClause, whereArgs)
    }
    
    /**
     * Get user count by sysNo
     */
    fun getUserCount(sysNo: Int): Int {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT COUNT(*) FROM users WHERE sys_no = ?"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            if (cursor.moveToFirst()) {
                cursor.getInt(0)
            } else {
                0
            }
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // BULK OPERATIONS - EXISTING (KEEP AS IS)
    // ===================================================================
   
    fun insertUsers(users: List<User>): List<Long> {
        val db = dbHelper.writableDatabase
        val insertedIds = mutableListOf<Long>()
       
        db.beginTransaction()
        try {
            for (user in users) {
                val id = insertUser(user)
                insertedIds.add(id)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
       
        return insertedIds
    }
   
    fun deleteAllUsers(sysNo: Int): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "sys_no = ?"
        val whereArgs = arrayOf(sysNo.toString())
       
        return db.delete("users", whereClause, whereArgs)
    }

    // ===================================================================
    // HELPER METHODS - UPDATED
    // ===================================================================
   
    private fun cursorToUser(cursor: android.database.Cursor): User {
        return User(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
            username = cursor.getString(cursor.getColumnIndexOrThrow("username")) ?: "",
            fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name")),
            email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
            phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
            password = cursor.getString(cursor.getColumnIndexOrThrow("password")) ?: "",
            role = cursor.getString(cursor.getColumnIndexOrThrow("role")) ?: "cashier",
            status = cursor.getString(cursor.getColumnIndexOrThrow("status")) ?: "active",
            shopId = getNullableLong(cursor, "shop_id"),
            lastLogin = cursor.getString(cursor.getColumnIndexOrThrow("last_login")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            updatedAt = getStringOrNull(cursor, "updated_at"),
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no"))
        )
    }
   
    private fun userToContentValues(user: User): ContentValues {
        return ContentValues().apply {
            put("user_id", user.id)
            put("username", user.username)
            put("full_name", user.fullName)
            put("email", user.email)
            put("phone", user.phone)
            put("password", user.password)
            put("role", user.role)
            put("status", user.status)
            put("shop_id", user.shopId)
            put("last_login", user.lastLogin)
            put("created_at", user.createdAt)
            put("updated_at", user.updatedAt ?: getCurrentTimestamp())
            put("sys_no", user.sysNo)
        }
    }
   
    private fun getNullableLong(cursor: android.database.Cursor, columnName: String): Long? {
        val index = cursor.getColumnIndexOrThrow(columnName)
        return if (cursor.isNull(index)) null else cursor.getLong(index)
    }
    
    private fun getStringOrNull(cursor: android.database.Cursor, columnName: String): String? {
        val index = cursor.getColumnIndexOrThrow(columnName)
        return if (cursor.isNull(index)) null else cursor.getString(index)
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
    }
   
    fun close() {
        dbHelper.close()
    }
}