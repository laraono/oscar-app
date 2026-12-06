package com.example.oscar_app.controllers

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscar_app.R
import com.example.oscar_app.data.RetrofitClient
import com.example.oscar_app.models.LoginRequestModel
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var nomeUser: EditText
    private lateinit var senha: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var entrar: Button
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        tokenManager = TokenManager(this)

        nomeUser = findViewById(R.id.nomeUser)
        senha = findViewById(R.id.senha)
        progressBar = findViewById(R.id.progressBar3)
        entrar = findViewById(R.id.entrar)

        progressBar.visibility = View.GONE

        entrar.setOnClickListener {
            login()
        }
    }

    private fun login() {
        val userText = nomeUser.text.toString()
        val passText = senha.text.toString()

        if (userText.isBlank() || passText.isBlank()) {
            showError("Campos obrigatórios")
            return
        }

        val loginModel = LoginRequestModel(userText, passText)

        showLoading()
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.voteApi.login(loginModel)
                val token = response.body()?.token

                if (response.isSuccessful && !token.isNullOrBlank()) {
                    // 200 = usuário já votou e 404 = ainda não
                    val voto = try {
                        val responseVoto = RetrofitClient.voteApi.getVotar(token)
                        if (responseVoto.isSuccessful) responseVoto.body() else null
                    } catch (e: Exception) {
                        Log.e("LOGIN", "Falha ao consultar voto", e)
                        null
                    }

                    withContext(Dispatchers.Main) {
                        hideLoading()

                        tokenManager.limparVotos()
                        tokenManager.salvarUsuario(userText)

                        val filme = voto?.filme
                        val diretor = voto?.diretor
                        if (filme?.id != null && diretor?.id != null) {
                            tokenManager.salvarVotoFilme(filme.id, filme.nome)
                            tokenManager.salvarVotoDiretor(diretor.id, diretor.nome)
                            tokenManager.jaVotou()
                        }

                        startActivity(
                            Intent(this@MainActivity, MenuActivity::class.java)
                                .putExtra("token", token)
                        )
                        finish()
                    }
                } else {
                    val errorBodyText = response.errorBody()?.string()
                    val message = try {
                        if (!errorBodyText.isNullOrBlank()) {
                            JSONObject(errorBodyText).optString("erro").takeIf { it.isNotBlank() }
                        } else null
                    } catch (e: Exception) {
                        null
                    } ?: "Erro na requisição (HTTP ${response.code()})"

                    throw RuntimeException(message)
                }
            } catch (err: Exception) {
                Log.e("LOGIN", "Erro na requisição", err)
                withContext(Dispatchers.Main) {
                    hideLoading()
                    showError(err.message ?: "Erro ao realizar login")
                }
            }
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        entrar.isEnabled = false
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
        entrar.isEnabled = true
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
