package com.example.myschedule.domain


import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>

    suspend fun signInWithGoogleToken(idToken: String): Result<User>

    suspend fun signOut()
}



