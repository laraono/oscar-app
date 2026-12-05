package com.example.oscar_app.controllers

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.oscar_app.R
import com.example.oscar_app.data.RetrofitClient
import com.example.oscar_app.models.Filme
import com.example.oscar_app.services.FilmeAdapter
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FilmeActivity : AppCompatActivity() {

    private lateinit var filmesRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnVoltar: Button
    private val filmes = ArrayList<Filme>()
    private lateinit var filmeAdapter: FilmeAdapter
    private var selectedFilmeId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_filme)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        filmesRecyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        btnVoltar = findViewById(R.id.btnVoltar)

        filmesRecyclerView.layoutManager = LinearLayoutManager(this)
        filmeAdapter = FilmeAdapter(filmes) { clickedMovie ->
            selectedFilmeId = clickedMovie.id
            val intent = Intent(this, FilmeDetalhesActivity::class.java).apply {
                putExtra("nome", clickedMovie.nome)
                putExtra("genero", clickedMovie.genero)
                putExtra("foto", clickedMovie.foto)
                putExtra("id", clickedMovie.id)
            }
            startActivity(intent)
        }
        filmesRecyclerView.adapter = filmeAdapter

        val tokenManager = TokenManager(this)
        if (tokenManager.lerJaVotou().equals("sim")) {
            findViewById<TextView>(R.id.avisoVotou).visibility = View.VISIBLE
            filmeAdapter.bloquear(tokenManager.lerFilmeId())
        }

        carregarFilmes()

        btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun carregarFilmes() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.oscarDataAPI.getFilmes()
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        filmes.clear()
                        filmes.addAll(response.body()!!)
                        filmeAdapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this@FilmeActivity, "Erro ao carregar filmes", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@FilmeActivity, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
