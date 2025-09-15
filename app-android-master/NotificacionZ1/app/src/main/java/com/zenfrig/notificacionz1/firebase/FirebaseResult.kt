package com.zenfrig.notificacionz1.firebase

sealed class FirebaseResult {
    data class Success(val data: Map<String, Any>) : FirebaseResult()
    data class Error(val message: String) : FirebaseResult()
}