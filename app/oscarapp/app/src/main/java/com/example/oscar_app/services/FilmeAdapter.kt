package com.example.oscar_app.services

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.oscar_app.R
import com.example.oscar_app.models.Filme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class FilmeAdapter(
    private val filmes: List<Filme>,
    private val onMovieClick: (Filme) -> Unit
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {

    private var selectedPosition = -1

    class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBtn: ImageButton = itemView.findViewById(R.id.imgBtn)
        val semFoto: TextView = itemView.findViewById(R.id.semFoto)
        val nome: TextView = itemView.findViewById(R.id.nome)
        val genero: TextView = itemView.findViewById(R.id.genero)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.recycable_item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = filmes[position]
        holder.nome.text = filme.nome
        holder.genero.text = filme.genero

        holder.imgBtn.setImageDrawable(null)

        if (filme.foto.isNotBlank()) {
            holder.imgBtn.visibility = View.VISIBLE
            holder.semFoto.visibility = View.GONE
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val url = URL(filme.foto)
                    val bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream())
                    withContext(Dispatchers.Main) {
                        if (bmp != null) {
                            holder.imgBtn.setImageBitmap(bmp)
                            holder.imgBtn.visibility = View.VISIBLE
                            holder.semFoto.visibility = View.GONE
                        } else {
                            holder.imgBtn.setImageDrawable(null)
                            holder.imgBtn.visibility = View.GONE
                            holder.semFoto.visibility = View.VISIBLE
                        }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        holder.imgBtn.setImageDrawable(null)
                        holder.imgBtn.visibility = View.GONE
                        holder.semFoto.visibility = View.VISIBLE
                    }
                }
            }
        } else {
            holder.imgBtn.setImageDrawable(null)
            holder.imgBtn.visibility = View.GONE
            holder.semFoto.visibility = View.VISIBLE
        }

        holder.imgBtn.setOnClickListener {
            val oldPosition = selectedPosition
            selectedPosition = holder.bindingAdapterPosition
            if (selectedPosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(oldPosition)
                notifyItemChanged(selectedPosition)
                onMovieClick(filme)
            }
        }

        holder.itemView.setOnClickListener {
            holder.imgBtn.performClick()
        }
    }

    override fun getItemCount(): Int = filmes.size
}
