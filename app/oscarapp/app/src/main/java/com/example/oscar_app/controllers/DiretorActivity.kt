package com.example.oscar_app.controllers

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.oscar_app.R
import com.example.oscar_app.data.RetrofitClient
import com.example.oscar_app.models.Diretor
import com.example.oscar_app.services.DiretorAdapter
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiretorActivity : AppCompatActivity() {
    private var diretores = ArrayList<Diretor>()
    private lateinit var progressBar: ProgressBar
    private lateinit var diretoresRecyclerView: RecyclerView
    private lateinit var diretorAdapter: DiretorAdapter

    private var selectedDiretorId: String? = null
    private var selectedDiretorName: String? = null

    private lateinit var tokenManager: TokenManager
    private lateinit var btnConfirmar: Button
    private lateinit var btnVoltar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_diretor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        progressBar = findViewById(R.id.progressBar2)
        diretoresRecyclerView = findViewById(R.id.diretores)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        btnVoltar = findViewById(R.id.btnVoltar)

        tokenManager = TokenManager(this)

        diretoresRecyclerView.layoutManager = LinearLayoutManager(this)
        diretorAdapter = DiretorAdapter(diretores) { clickedDiretor ->
            selectedDiretorId = clickedDiretor.id
            selectedDiretorName = clickedDiretor.nome
        }
        diretoresRecyclerView.adapter = diretorAdapter

        carregarDiretores()

        btnVoltar.setOnClickListener {
            finish()
        }

        if(tokenManager.lerJaVotou().equals("sim")){
            btnConfirmar.isEnabled = false
            findViewById<TextView>(R.id.avisoVotou).visibility = View.VISIBLE
            diretorAdapter.bloquear(tokenManager.lerDiretorId())
        }

        btnConfirmar.setOnClickListener {
            confirmarEVotar()
        }
    }

    private fun carregarDiretores() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.oscarDataAPI.getDiretores()
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        diretores.clear()
                        diretores.addAll(response.body()!!)
                        diretorAdapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(
                            this@DiretorActivity,
                            "Erro ao carregar diretores",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@DiretorActivity, "Erro: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }

    private fun confirmarEVotar() {
        if(tokenManager.lerJaVotou().equals("sim")){
        Toast.makeText(this, "Você já concluiu o processo de votação.", Toast.LENGTH_SHORT).show()
        return}

        if (selectedDiretorId.isNullOrBlank() || selectedDiretorName.isNullOrBlank()) {
            Toast.makeText(this, "Escolha um diretor", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Seleção")
            .setMessage("Você deseja selecionar o(a) diretor(a) '$selectedDiretorName'?")
            .setPositiveButton("Confirmar") { _, _ ->
                tokenManager.salvarVotoDiretor(selectedDiretorId, selectedDiretorName)
                Toast.makeText(this, "Diretor selecionado com sucesso!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, ConfirmarVotoActivity::class.java)
                startActivity(intent)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}