package com.example.oscar_app.services

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("votos", Context.MODE_PRIVATE)
    // ele guarda dentro de uma pasta privada o votos.xml. PRIVATE = só o app vê

    fun salvarUsuario(usuario: String) {
        prefs.edit().putString("usuario", usuario.trim()).apply()
    }

    fun lerUsuario(): String? = prefs.getString("usuario", null)

    fun limparVotos() {
        prefs.edit().remove("usuario").apply()
        prefs.edit().remove("filmeId").apply()
        prefs.edit().remove("filmeNome").apply()
        prefs.edit().remove("diretorId").apply()
        prefs.edit().remove("diretorNome").apply()
        prefs.edit().remove("jaVotou").apply()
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

    fun jaVotou(){
        prefs.edit().putString("jaVotou", "sim")
            .apply()
    }

    fun lerJaVotou(): String? = prefs.getString("jaVotou", null)
    fun lerDiretorId(): String? = prefs.getString("diretorId", null)
    fun lerFilmeId(): String? = prefs.getString("filmeId", null)
    fun lerDiretorNome(): String? = prefs.getString("diretorNome", null)
    fun lerFilmeNome(): String? = prefs.getString("filmeNome", null)
}
