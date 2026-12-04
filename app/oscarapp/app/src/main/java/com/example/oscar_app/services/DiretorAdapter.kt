package com.example.oscar_app.services

import android.graphics.BitmapFactory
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
}
