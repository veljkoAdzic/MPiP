package com.example.mpipcomunication.data.auth

import com.example.mpipcomunication.ui.screens.auth.UserRole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Date

class AuthRepository {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val uid get() = auth.currentUser!!.uid

    val isLoggedIn get() = auth.currentUser != null

    fun logout() = auth.signOut()

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password). await()
    }

    suspend fun register(email: String, password: String, name: String, role: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
        db.collection("users").document(uid)
            .set(mapOf("name" to name, "role" to role)).await()
    }

    suspend fun createCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

        val rnd = SecureRandom()
        val code = (1..8).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
        val expires = Timestamp(Date(System.currentTimeMillis() + 10 * 60_000))
        db.collection("linkCodes").document(code)
            .set(mapOf("elderlyUid" to uid, "expiresAt" to expires)).await()
        return code
    }

    suspend fun currentRole(): UserRole {
        val doc = db.collection("users").document(uid).get().await()
        return when (doc.getString("role")) {
            "elderly" -> UserRole.Elder
            "caretaker" -> UserRole.Caregiver
            "doctor" -> UserRole.Doctor
            else -> error("Missing role")
        }
    }

}