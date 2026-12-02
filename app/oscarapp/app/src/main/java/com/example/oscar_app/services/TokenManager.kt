package com.example.oscar_app.services

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    // ele guarda dentro de uma pasta privada o auth.xml. PRIVATE = só o app vê

    fun salvar(token: String) {
        prefs.edit().putString("token", token.trim()).apply()
    }

    fun ler(): String? {
        return prefs.getString("token", null)
    }

    fun limpar() {
        prefs.edit().remove("token").apply()
    }
}