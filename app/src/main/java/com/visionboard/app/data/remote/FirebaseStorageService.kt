package com.visionboard.app.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseStorageService @Inject constructor() {
    
    private val storage = FirebaseStorage.getInstance()
    
    suspend fun uploadProfileImage(userId: String, imageUri: Uri): Result<String> = try {
        val filename = "profile_${userId}_${System.currentTimeMillis()}.jpg"
        val reference = storage.reference
            .child("users")
            .child(userId)
            .child("profile")
            .child(filename)
        
        reference.putFile(imageUri).await()
        
        val downloadUrl = reference.downloadUrl.await().toString()
        Result.success(downloadUrl)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun uploadVisionImage(userId: String, imageUri: Uri): Result<String> = try {
        val filename = "vision_${System.currentTimeMillis()}.jpg"
        val reference = storage.reference
            .child("users")
            .child(userId)
            .child("visions")
            .child(filename)
        
        reference.putFile(imageUri).await()
        
        val downloadUrl = reference.downloadUrl.await().toString()
        Result.success(downloadUrl)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun deleteImage(imageUrl: String): Result<Unit> = try {
        val reference = storage.getReferenceFromUrl(imageUrl)
        reference.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
