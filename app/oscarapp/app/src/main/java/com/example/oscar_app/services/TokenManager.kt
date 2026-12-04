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


    // armazena voto
    fun salvarVotoFilme(filmeId: String?, filmeNome: String?) {
        prefs.edit()
            .putString("filmeId", filmeId)
            .putString("filmeNome", filmeNome)
            .apply()
    }

    fun salvarVotoDiretor(diretorId: String?, diretorNome: String?) {
        prefs.edit()
            .putString("diretorId", diretorId)
            .putString("diretorNome", diretorNome)
            .apply()
    }

    fun lerDiretorId(): String? = prefs.getString("diretorId", null)
    fun lerFilmeId(): String? = prefs.getString("filmeId", null)
    fun lerDiretorNome(): String? = prefs.getString("diretorNome", null)
    fun lerFilmeNome(): String? = prefs.getString("filmeNome", null)
}
