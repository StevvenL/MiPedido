package com.mipedido.android
import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("mipedido_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "auth_token"
    }

    // Guarda el token recibido en /api/login/
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    // Devuelve el token crudo (o null si no ha iniciado sesión)
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    // Devuelve la cabecera lista para Django REST Framework
    fun getAuthHeader(): String? {
        val token = getToken() ?: return null
        return "Token $token"
    }

    // Borra el token al cerrar sesión
    fun clearSession() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }
}