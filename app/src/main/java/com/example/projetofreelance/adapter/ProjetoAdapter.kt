package com.example.projetofreelance.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
// 1. IMPORTE AS NOVAS CLASSES
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.DocumentSnapshot
// ---
import com.example.projetofreelance.databinding.ItemProjetoBinding
import com.example.projetofreelance.model.Projeto
import com.example.projetofreelance.view.ProjetoDetalheActivity

// 2. MUDE A DECLARAÇÃO DA CLASSE
class ProjetoAdapter(
    options: FirestoreRecyclerOptions<Projeto> // Agora recebe 'options'
) : FirestoreRecyclerAdapter<Projeto, ProjetoAdapter.ProjetoViewHolder>(options) {
    //    ^ (HERDA DE FirestoreRecyclerAdapter, não de RecyclerView.Adapter)

    // O ViewHolder continua igual
    inner class ProjetoViewHolder(val binding: ItemProjetoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(projeto: Projeto) {
            binding.tvTituloProjeto.text = projeto.titulo
            binding.tvOrcamentoProjeto.text = "R$ ${projeto.orcamento}"
            binding.tvClienteNome.text = "Postado por: ${projeto.clienteNome}"
            binding.chipStatus.text = projeto.status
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

    // 3. MUDE A ASSINATURA DE onBindViewHolder
    override fun onBindViewHolder(holder: ProjetoViewHolder, position: Int, projeto: Projeto) {
        holder.bind(projeto) // O 'projeto' já vem pronto

        holder.itemView.setOnClickListener {
            // Pega o "snapshot" (a referência do documento)
            val snapshot: DocumentSnapshot = snapshots.getSnapshot(position)
            val projetoId = snapshot.id // Pegamos o ID do documento!

            val context = holder.itemView.context
            val intent = Intent(context, ProjetoDetalheActivity::class.java)

            // Envia o objeto 'Projeto' e o 'ID' do documento
            intent.putExtra("PROJETO_EXTRA", projeto)
            intent.putExtra("PROJETO_ID_EXTRA", projetoId)

            context.startActivity(intent)
        }
    }
}