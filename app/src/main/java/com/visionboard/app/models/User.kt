package com.visionboard.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val bio: String = ""
) : Serializable

// DTO for Firestore
data class UserFirestoreDTO(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val bio: String = ""
) {
    fun toUser(): User = User(
        id = id,
        name = name,
        email = email,
        avatarUrl = avatarUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
        bio = bio
    )
}

fun User.toFirestoreDTO(): UserFirestoreDTO = UserFirestoreDTO(
    id = id,
    name = name,
    email = email,
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    updatedAt = updatedAt,
    bio = bio
)
