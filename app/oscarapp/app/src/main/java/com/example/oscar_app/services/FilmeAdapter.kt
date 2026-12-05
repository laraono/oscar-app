package com.example.oscar_app.services

import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import com.google.android.material.card.MaterialCardView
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
    private var bloqueado = false
    private var votadoId: String? = null

    fun bloquear(filmeVotadoId: String?) {
        bloqueado = true
        votadoId = filmeVotadoId
        notifyDataSetChanged()
    }

    class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card = itemView as MaterialCardView
        val corOriginal: ColorStateList = card.cardBackgroundColor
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

        if (bloqueado) {
            val foiVotado = filme.id.toString() == votadoId
            if (foiVotado) {
                holder.card.setCardBackgroundColor(Color.parseColor(COR_VOTADO))
                holder.card.strokeColor = Color.parseColor(COR_BORDA_VOTADO)
                holder.card.strokeWidth = (2 * holder.card.resources.displayMetrics.density).toInt()
                holder.card.alpha = 1f
                holder.imgBtn.clearColorFilter()
            } else {
                holder.card.setCardBackgroundColor(Color.parseColor(COR_BLOQUEADO))
                holder.card.strokeWidth = 0
                holder.card.alpha = 0.6f
                holder.imgBtn.colorFilter = FILTRO_CINZA // foto em cinza
            }

            holder.imgBtn.setOnClickListener { onMovieClick(filme) }
            holder.imgBtn.isClickable = true
            holder.itemView.setOnClickListener { onMovieClick(filme) }
            holder.itemView.isClickable = true
            return
        }

        holder.card.setCardBackgroundColor(holder.corOriginal)
        holder.card.strokeWidth = 0
        holder.card.alpha = 1f
        holder.imgBtn.clearColorFilter()
        holder.imgBtn.isClickable = true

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

    companion object {
        private const val COR_BLOQUEADO = "#E4E4E4"
        private const val COR_VOTADO = "#E8F5E9"
        private const val COR_BORDA_VOTADO = "#2E7D32"
        private val FILTRO_CINZA = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    }
}
