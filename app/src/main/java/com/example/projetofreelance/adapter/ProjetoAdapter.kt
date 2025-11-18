package com.example.projetofreelance.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projetofreelance.databinding.ItemProjetoBinding
import com.example.projetofreelance.model.Projeto
import com.example.projetofreelance.view.ProjetoDetalheActivity

class ProjetoAdapter : ListAdapter<ProjetoItem, ProjetoAdapter.ProjetoViewHolder>(ProjetoDiffCallback()) {

    inner class ProjetoViewHolder(val binding: ItemProjetoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ProjetoItem) {
            val projeto = item.projeto
            binding.tvTituloProjeto.text = projeto.titulo
            binding.tvOrcamentoProjeto.text = "R$ ${projeto.orcamento}"
            binding.tvClienteNome.text = "Postado por: ${projeto.clienteNome}"
            binding.chipStatus.text = projeto.status

            itemView.setOnClickListener {
                val context = itemView.context
                val intent = Intent(context, ProjetoDetalheActivity::class.java)
                intent.putExtra("PROJETO_EXTRA", projeto)
                intent.putExtra("PROJETO_ID_EXTRA", item.id)
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjetoViewHolder {
        val binding = ItemProjetoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProjetoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjetoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

data class ProjetoItem(
    val id: String,
    val projeto: Projeto
)
class ProjetoDiffCallback : DiffUtil.ItemCallback<ProjetoItem>() {
    override fun areItemsTheSame(oldItem: ProjetoItem, newItem: ProjetoItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: ProjetoItem, newItem: ProjetoItem): Boolean {
        return oldItem.projeto == newItem.projeto
    }
}