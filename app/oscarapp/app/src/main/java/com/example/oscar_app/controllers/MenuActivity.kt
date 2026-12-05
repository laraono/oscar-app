package com.example.oscar_app.controllers

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscar_app.R
import com.example.oscar_app.data.RetrofitClient
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuActivity : AppCompatActivity() {
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        tokenManager = TokenManager(this)

        val tokenTextView = findViewById<android.widget.TextView>(R.id.tokenTextView)
        val token = tokenManager.ler()
        tokenTextView.text = if (!token.isNullOrBlank()) "Seu token de votação: $token" else "Token não encontrado"

        findViewById<Button>(R.id.FilmeBtn).setOnClickListener {
            startActivity(Intent(this, FilmeActivity::class.java))
        }

        findViewById<Button>(R.id.diretorBtn).setOnClickListener {
            startActivity(Intent(this, DiretorActivity::class.java))
        }

        findViewById<Button>(R.id.confirmarVoto).setOnClickListener {
            startActivity(Intent(this, ConfirmarVotoActivity::class.java))
        }

        findViewById<Button>(R.id.logout).setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val token = tokenManager.ler()
                RetrofitClient.voteApi.logout("$token")

                withContext(Dispatchers.Main) {
                    tokenManager.limpar()
                    tokenManager.limparVotos()
                    startActivity(Intent(this@MenuActivity, MainActivity::class.java))
                    finish()
                }
            } catch (err: Exception) {
                Log.e("LOGOUT", "Erro no logout", err)
                withContext(Dispatchers.Main) {
                    tokenManager.limpar()
                    tokenManager.limparVotos()
                    startActivity(Intent(this@MenuActivity, MainActivity::class.java))
                    finish()
                }
            }
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
