package com.example.oscar_app.controllers

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.oscar_app.R
import com.example.oscar_app.services.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class FilmeDetalhesActivity : AppCompatActivity() {
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_filme_detalhes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tokenManager = TokenManager(this)

        val nome = intent.getStringExtra("nome") ?: ""
        val genero = intent.getStringExtra("genero") ?: ""
        val foto = intent.getStringExtra("foto") ?: ""
        val id = intent.getStringExtra("id") ?: ""

        val tvNome = findViewById<TextView>(R.id.textView2)
        val tvGenero = findViewById<TextView>(R.id.textView3)
        val btnVoltar = findViewById<Button>(R.id.button)
        val btnConfirm = findViewById<Button>(R.id.confirm)
        val img = findViewById<ImageView>(R.id.img)
        val semFoto = findViewById<TextView>(R.id.semFoto)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarDetalhes)

        tvNome.text = nome
        tvGenero.text = genero
        semFoto.visibility = View.GONE
        img.visibility = View.VISIBLE

        if (foto.isNotBlank()) {
            progressBar.visibility = View.VISIBLE
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val url = URL(foto)
                    val bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream())
                    withContext(Dispatchers.Main) {
                        progressBar.visibility = View.GONE
                        if (bmp != null) {
                            img.setImageBitmap(bmp)
                            img.visibility = View.VISIBLE
                            semFoto.visibility = View.GONE
                        } else {
                            img.visibility = View.INVISIBLE
                            semFoto.visibility = View.VISIBLE
                        }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        progressBar.visibility = View.GONE
                        img.visibility = View.INVISIBLE
                        semFoto.visibility = View.VISIBLE
                    }
                }
            }
        } else {
            progressBar.visibility = View.GONE
            img.visibility = View.INVISIBLE
            semFoto.visibility = View.VISIBLE
        }

        btnVoltar.setOnClickListener {
            finish()
        }

        if(tokenManager.lerJaVotou().equals("sim")){
            btnConfirm.isEnabled = false
            findViewById<TextView>(R.id.avisoVotou).visibility = View.VISIBLE
        }

        btnConfirm.setOnClickListener {
           confirmarEVotar(id, nome)
        }
    }

    private fun confirmarEVotar(filmeId: String, filmeNome: String) {

        if(tokenManager.lerJaVotou().equals("sim")){
            Toast.makeText(this, "Você já concluiu o processo de votação.", Toast.LENGTH_SHORT).show()
            return}

        AlertDialog.Builder(this)
            .setTitle("Confirmar Seleção")
            .setMessage("Você deseja selecionar o filme '$filmeNome'?")
            .setPositiveButton("Confirmar") { _, _ ->
                tokenManager.salvarVotoFilme(filmeId, filmeNome)
                Toast.makeText(this, "Filme selecionado com sucesso!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, ConfirmarVotoActivity::class.java)
                startActivity(intent)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

