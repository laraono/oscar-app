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
            tvFalha.text = "Você já concluiu o processo de votação."
        }

        btnVoltar.setOnClickListener {
            finish()
        }

        btnConfirmar.setOnClickListener {
            confirmar()
        }
    }

    private fun confirmar() {
        val tokenDigitado = editToken.text.toString()
        val tokenNoSistema = tokenManager.ler()

        if (tokenDigitado.isBlank()) {
            Toast.makeText(this, "Por favor, digite o Token", Toast.LENGTH_SHORT).show()
            return
        }

        if (tokenNoSistema.isNullOrBlank()) {
            Toast.makeText(this, "Erro interno: Token de sessão não encontrado.", Toast.LENGTH_SHORT).show()
            return
        }

        if (tokenDigitado != tokenNoSistema) {
            Toast.makeText(this, "O Token digitado é inválido.", Toast.LENGTH_SHORT).show()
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
                            token = tokenDigitado,
                            votoModel = VotoModel(diretorId, filmeId)
                        )
                        withContext(Dispatchers.Main) {
                            if (response.isSuccessful) {
                                tvSucesso.text = "Voto confirmado com sucesso!"
                                tvFalha.text = ""
                                tokenManager.jaVotou()
                            } else {
                                val errorBodyText = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                                val error = JSONObject(errorBodyText).optString("erro")
                                throw RuntimeException(error)
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            tvFalha.text = "Erro ao confirmar voto: ${e.message}"
                            tvSucesso.text = ""
                        }
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
