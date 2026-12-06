package com.example.oscar_app.controllers

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscar_app.R
import com.example.oscar_app.data.RetrofitClient
import com.example.oscar_app.models.VotoModel
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ConfirmarVotoActivity : AppCompatActivity() {
    private lateinit var tokenManager: TokenManager
    private lateinit var tvDiretor: TextView
    private lateinit var tvFilme: TextView
    private lateinit var tvSucesso: TextView
    private lateinit var tvFalha: TextView
    private lateinit var editToken: android.widget.EditText
    private lateinit var btnConfirmar: Button
    private lateinit var btnVoltar: Button

    private var diretorId: String? = null
    private var filmeId: String? = null
    private var diretorNome: String? = null
    private var filmeNome: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_voto)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tokenManager = TokenManager(this)
        tvDiretor = findViewById(R.id.diretor)
        tvFilme = findViewById(R.id.filme)
        editToken = findViewById(R.id.editToken)
        tvSucesso = findViewById(R.id.sucesso)
        tvFalha = findViewById(R.id.falha)
        btnConfirmar = findViewById(R.id.button3)
        btnVoltar = findViewById(R.id.button4)

        diretorId = tokenManager.lerDiretorId()
        filmeId = tokenManager.lerFilmeId()
        diretorNome = tokenManager.lerDiretorNome()
        filmeNome = tokenManager.lerFilmeNome()

        tvSucesso.text = ""
        tvFalha.text = ""

        tvDiretor.text = if (diretorNome != null) "Diretor: $diretorNome" else "Diretor ainda não votado"
        tvFilme.text = if (filmeNome != null) "Filme: $filmeNome" else "Filme ainda não votado"

        if (diretorId == null || filmeId == null) {
            btnConfirmar.isEnabled = false
        }

        if (tokenManager.lerJaVotou().equals("sim")) {
            btnConfirmar.isEnabled = false
            editToken.isEnabled = false
            tvFalha.text = "Você já concluiu o processo de votação."
        }

        btnVoltar.setOnClickListener {
            finish()
        }

        btnConfirmar.setOnClickListener {
            confirmar()
        }
    }

    private fun mostrarResultado(titulo: String, mensagem: String) {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun confirmar() {
        val tokenDigitado = editToken.text.toString()
        val usuario = tokenManager.lerUsuario()

        if (tokenDigitado.isBlank()) {
            Toast.makeText(this, "Por favor, digite o Token", Toast.LENGTH_SHORT).show()
            return
        }

        if (usuario.isNullOrBlank()) {
            Toast.makeText(this, "Erro interno: usuário não encontrado. Faça login novamente.", Toast.LENGTH_SHORT).show()
            return
        }

        if (diretorId == null || filmeId == null) {
            Toast.makeText(this, "Falha na leitura dos IDs", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Seleção")
            .setMessage("Você deseja confirmar seu voto? Esta ação não pode ser desfeita.")
            .setPositiveButton("Confirmar") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.voteApi.votar(
                            token = tokenDigitado.trim(),
                            votoModel = VotoModel(usuario, diretorId, filmeId)
                        )
                        withContext(Dispatchers.Main) {
                            if (response.isSuccessful) {
                                tvSucesso.text = "Voto confirmado com sucesso!"
                                tvFalha.text = ""
                                tokenManager.jaVotou()
                                btnConfirmar.isEnabled = false
                                editToken.isEnabled = false
                                mostrarResultado("Sucesso", "Voto confirmado com sucesso!")
                            } else {
                                val errorBodyText = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                                val error = errorBodyText
                                    ?.let { JSONObject(it).optString("erro") }
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "HTTP ${response.code()}"
                                throw RuntimeException(error)
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            tvFalha.text = "Erro ao confirmar voto: ${e.message}"
                            tvSucesso.text = ""
                            mostrarResultado("Falha", "Erro ao confirmar voto: ${e.message}")
                        }
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
