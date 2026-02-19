package com.example.e_wastehub.data.repository

import com.example.e_wastehub.data.model.AppUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun register(name: String, email: String, password: String, role: String): Result<Unit> {
        return try {
            val res = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = res.user?.uid ?: return Result.failure(Exception("UID not found"))

            val user = AppUser(uid = uid, name = name, email = email, role = role)
            db.collection("users").document(uid).set(user).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun getCurrentUserRole(): Result<String> {
        return try {
            val uid = currentUid() ?: return Result.failure(Exception("Not logged in"))
            val snap = db.collection("users").document(uid).get().await()
            Result.success(snap.getString("role") ?: "USER")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
