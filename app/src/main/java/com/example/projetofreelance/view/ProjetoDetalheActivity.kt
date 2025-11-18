package com.example.projetofreelance.view

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.projetofreelance.databinding.ActivityProjetoDetalheBinding
import com.example.projetofreelance.model.Projeto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class ProjetoDetalheActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProjetoDetalheBinding
    private var projeto: Projeto? = null
    private var projetoId: String? = null
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var nomeUsuarioLogado: String? = null
    private var idUsuarioLogado: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjetoDetalheBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth
        db = Firebase.firestore

        projeto = getProjetoDoIntent()
        projetoId = getProjetoIdDoIntent()

        if (projeto == null || projetoId == null) {
            Toast.makeText(this, "Erro ao carregar projeto.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        preencherDados(projeto!!)
        buscarDadosUsuarioLogado()

        binding.btnDetalheAcao.setOnClickListener {
            when(binding.btnDetalheAcao.text) {
                "Candidatar-se ao Projeto" -> candidatarAoProjeto()
                "Enviar Avaliação" -> enviarAvaliacao()
            }
        }

        binding.btnConcluirProjeto.setOnClickListener {
            concluirProjeto()
        }

        binding.btnExcluirProjeto.setOnClickListener {
            confirmarExclusao()
        }
    }

    private fun getProjetoIdDoIntent(): String? {
        return intent.getStringExtra("PROJETO_ID_EXTRA")
    }

    private fun getProjetoDoIntent(): Projeto? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("PROJETO_EXTRA", Projeto::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("PROJETO_EXTRA") as? Projeto
        }
    }

    private fun buscarDadosUsuarioLogado() {
        idUsuarioLogado = auth.currentUser?.uid
        if (idUsuarioLogado == null) {
            atualizarUI()
            return
        }

        db.collection("usuarios").document(idUsuarioLogado!!)
            .get()
            .addOnSuccessListener { document ->
                nomeUsuarioLogado = document.getString("nomeUsuario")
                atualizarUI()
            }
            .addOnFailureListener {
                atualizarUI()
            }
    }

    private fun preencherDados(projeto: Projeto) {
        binding.tvDetalheTitulo.text = projeto.titulo
        binding.tvDetalheCliente.text = "Postado por: ${projeto.clienteNome}"
        binding.tvDetalheOrcamento.text = "R$ ${projeto.orcamento}"
        binding.chipDetalheStatus.text = projeto.status
        binding.tvDetalheDescricao.text = projeto.descricao

        if (projeto.avaliacaoNota != null) {
            mostrarBlocoAvaliacao(false)
            binding.ratingBarAvaliacao.rating = projeto.avaliacaoNota
            binding.edtComentarioAvaliacao.setText(projeto.avaliacaoComentario)
        }
    }

    private fun atualizarUI() {
        if (projeto == null) return

        binding.btnDetalheAcao.visibility = View.GONE
        binding.btnConcluirProjeto.visibility = View.GONE
        binding.btnExcluirProjeto.visibility = View.GONE
        esconderBlocoAvaliacao()

        if (idUsuarioLogado == projeto!!.clienteId) {

            binding.btnExcluirProjeto.visibility = View.VISIBLE

            if (projeto!!.status == "Em andamento") {
                binding.btnConcluirProjeto.visibility = View.VISIBLE

            } else if (projeto!!.status == "Concluído") {
                if (projeto!!.avaliacaoNota == null) {
                    mostrarBlocoAvaliacao(true)
                    binding.btnDetalheAcao.text = "Enviar Avaliação"
                    binding.btnDetalheAcao.visibility = View.VISIBLE
                } else {
                    mostrarBlocoAvaliacao(false)
                }
            }

        } else if (idUsuarioLogado != null) {

            if (projeto!!.status == "Proposta enviada") {
                binding.btnDetalheAcao.text = "Candidatar-se ao Projeto"
                binding.btnDetalheAcao.visibility = View.VISIBLE

            } else if (projeto!!.status == "Em andamento" && projeto!!.freelancerId == idUsuarioLogado) {
                binding.btnDetalheAcao.text = "Você está neste projeto"
                binding.btnDetalheAcao.visibility = View.VISIBLE
                binding.btnDetalheAcao.isEnabled = false

            } else if (projeto!!.status == "Em andamento") {
                binding.btnDetalheAcao.text = "Projeto em Andamento"
                binding.btnDetalheAcao.visibility = View.VISIBLE
                binding.btnDetalheAcao.isEnabled = false
            }
        }

        if (projeto!!.status == "Concluído" && projeto!!.avaliacaoNota != null) {
            mostrarBlocoAvaliacao(false)
        }
    }

    private fun mostrarBlocoAvaliacao(habilitado: Boolean) {
        binding.dividerAvaliacao.visibility = View.VISIBLE
        binding.tvTituloAvaliacao.visibility = View.VISIBLE
        binding.ratingBarAvaliacao.visibility = View.VISIBLE
        binding.layoutComentarioAvaliacao.visibility = View.VISIBLE
        binding.ratingBarAvaliacao.isEnabled = habilitado
        binding.edtComentarioAvaliacao.isEnabled = habilitado
    }

    private fun esconderBlocoAvaliacao() {
        binding.dividerAvaliacao.visibility = View.GONE
        binding.tvTituloAvaliacao.visibility = View.GONE
        binding.ratingBarAvaliacao.visibility = View.GONE
        binding.layoutComentarioAvaliacao.visibility = View.GONE
    }

    private fun candidatarAoProjeto() {
        if (projetoId == null || idUsuarioLogado == null || nomeUsuarioLogado == null) return

        val atualizacao = hashMapOf<String, Any?>(
            "status" to "Em andamento",
            "freelancerId" to idUsuarioLogado,
            "freelancerNome" to nomeUsuarioLogado
        )

        db.collection("projetos").document(projetoId!!)
            .update(atualizacao)
            .addOnSuccessListener {
                Toast.makeText(this, "Você aceitou o projeto!", Toast.LENGTH_SHORT).show()
                projeto = projeto?.copy(
                    status = "Em andamento",
                    freelancerId = idUsuarioLogado,
                    freelancerNome = nomeUsuarioLogado
                )
                preencherDados(projeto!!)
                atualizarUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao aceitar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun concluirProjeto() {
        val atualizacao = hashMapOf<String, Any>("status" to "Concluído")

        db.collection("projetos").document(projetoId!!)
            .update(atualizacao)
            .addOnSuccessListener {
                Toast.makeText(this, "Projeto concluído! Agora você pode avaliar.", Toast.LENGTH_SHORT).show()
                projeto = projeto?.copy(status = "Concluído")
                preencherDados(projeto!!)
                atualizarUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao concluir: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun enviarAvaliacao() {
        val nota = binding.ratingBarAvaliacao.rating
        val comentario = binding.edtComentarioAvaliacao.text.toString().trim()

        if (nota == 0f) {
            Toast.makeText(this, "Por favor, dê uma nota (mínimo 1 estrela)", Toast.LENGTH_SHORT).show()
            return
        }

        val avaliacao = hashMapOf<String, Any?>(
            "avaliacaoNota" to nota,
            "avaliacaoComentario" to comentario
        )

        db.collection("projetos").document(projetoId!!)
            .update(avaliacao)
            .addOnSuccessListener {
                Toast.makeText(this, "Avaliação enviada!", Toast.LENGTH_SHORT).show()
                projeto = projeto?.copy(avaliacaoNota = nota, avaliacaoComentario = comentario)
                preencherDados(projeto!!)
                atualizarUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao avaliar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun confirmarExclusao() {
        AlertDialog.Builder(this)
            .setTitle("Excluir Projeto")
            .setMessage("Tem certeza que deseja excluir este projeto? Esta ação não pode ser desfeita.")
            .setPositiveButton("Excluir") { dialog, _ ->
                excluirProjeto()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun excluirProjeto() {
        if (projetoId == null) return

        db.collection("projetos").document(projetoId!!)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Projeto excluído com sucesso.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao excluir: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}