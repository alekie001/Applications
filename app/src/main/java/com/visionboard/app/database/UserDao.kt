package com.visionboard.app.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.visionboard.app.models.User
import androidx.lifecycle.LiveData

@Dao
interface UserDao {
    
    // Replace, so signing in works when a restored backup already holds this user.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)
    
    @Update
    suspend fun update(user: User)
    
    @Delete
    suspend fun delete(user: User)
    
    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: String): LiveData<User>
    
    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getCurrentUser(): User?
    
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUserLive(): LiveData<User>
    
    @Query("DELETE FROM users")
    suspend fun clearAll()
}
