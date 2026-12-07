package com.example.oscar_app.services

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import com.google.android.material.card.MaterialCardView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.oscar_app.R
import com.example.oscar_app.models.Filme
import coil3.dispose
import coil3.load
import coil3.request.crossfade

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
        val posterContainer: FrameLayout = itemView.findViewById(R.id.posterContainer)
        val imgBtn: ImageButton = itemView.findViewById(R.id.imgBtn)
        val progressPoster: ProgressBar = itemView.findViewById(R.id.progressPoster)
        val semFoto: TextView = itemView.findViewById(R.id.semFoto)
        val nome: TextView = itemView.findViewById(R.id.nome)
        val genero: TextView = itemView.findViewById(R.id.genero)

        fun mostrarSemFoto() {
            imgBtn.dispose()
            imgBtn.setImageDrawable(null)
            progressPoster.visibility = View.GONE
            posterContainer.visibility = View.GONE
            semFoto.visibility = View.VISIBLE
        }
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

        if (filme.foto.isNotBlank()) {
            holder.posterContainer.visibility = View.VISIBLE
            holder.semFoto.visibility = View.GONE
            // Coil: cache em memória/disco, redimensiona para a view e cancela ao reciclar
            holder.imgBtn.load(filme.foto) {
                crossfade(true)
                listener(
                    onStart = { holder.progressPoster.visibility = View.VISIBLE },
                    onSuccess = { _, _ -> holder.progressPoster.visibility = View.GONE },
                    onCancel = { holder.progressPoster.visibility = View.GONE },
                    onError = { _, _ -> holder.mostrarSemFoto() },
                )
            }
        } else {
            holder.mostrarSemFoto()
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

    override fun onViewRecycled(holder: FilmeViewHolder) {
        holder.imgBtn.dispose()
        holder.imgBtn.setImageDrawable(null)
        holder.progressPoster.visibility = View.GONE
        super.onViewRecycled(holder)
    }

    companion object {
        private const val COR_BLOQUEADO = "#E4E4E4"
        private const val COR_VOTADO = "#E8F5E9"
        private const val COR_BORDA_VOTADO = "#2E7D32"
        private val FILTRO_CINZA = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    }
}
