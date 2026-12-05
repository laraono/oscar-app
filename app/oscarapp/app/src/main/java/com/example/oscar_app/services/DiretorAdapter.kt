package com.example.oscar_app.services

import android.graphics.BitmapFactory
import android.graphics.Color
import com.google.android.material.card.MaterialCardView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.oscar_app.R
import com.example.oscar_app.models.Diretor
import com.example.oscar_app.models.Filme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class DiretorAdapter(
    private val diretores: List<Diretor>,
    private val onDiretorClick: (Diretor) -> Unit
) : RecyclerView.Adapter<DiretorAdapter.DiretorViewHolder>() {

    private var selectedPosition = -1
    private var bloqueado = false
    private var votadoId: String? = null

    fun bloquear(diretorVotadoId: String?) {
        bloqueado = true
        votadoId = diretorVotadoId
        notifyDataSetChanged()
    }

    class DiretorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val radioButton: RadioButton = itemView.findViewById(R.id.radioButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiretorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.recycable_item_diretor, parent, false)
        return DiretorViewHolder(view)
    }

    override fun onBindViewHolder(holder: DiretorViewHolder, position: Int) {
        val diretor = diretores[position]
        holder.radioButton.text = diretor.nome

        if (bloqueado) {
            val foiVotado = diretor.id.toString() == votadoId
            holder.radioButton.isChecked = foiVotado
            holder.radioButton.jumpDrawablesToCurrentState()
            holder.radioButton.setOnClickListener(null)
            holder.radioButton.isClickable = false

            val card = holder.itemView as MaterialCardView
            if (foiVotado) {
                card.setCardBackgroundColor(Color.parseColor(COR_VOTADO))
                card.strokeColor = Color.parseColor(COR_BORDA_VOTADO)
                card.strokeWidth = (2 * card.resources.displayMetrics.density).toInt()
                card.alpha = 1f
            } else {
                card.setCardBackgroundColor(Color.parseColor(COR_BLOQUEADO))
                card.strokeWidth = 0
                card.alpha = 0.6f
            }
            return
        }

        val card = holder.itemView as MaterialCardView
        card.setCardBackgroundColor(Color.parseColor(COR_NORMAL))
        card.strokeWidth = 0
        card.alpha = 1f
        holder.radioButton.isClickable = true
        holder.radioButton.isChecked = (position == selectedPosition)

        holder.radioButton.setOnClickListener {
            val clickedPosition = holder.bindingAdapterPosition
            if (clickedPosition != RecyclerView.NO_POSITION) {
                selectedPosition = clickedPosition
                notifyDataSetChanged()
                onDiretorClick(diretores[clickedPosition])
            }
        }
    }

    override fun getItemCount(): Int = diretores.size

    companion object {
        private const val COR_NORMAL = "#D0D0D0"
        private const val COR_BLOQUEADO = "#E4E4E4"
        private const val COR_VOTADO = "#E8F5E9"
        private const val COR_BORDA_VOTADO = "#2E7D32"
    }
}
