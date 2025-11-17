package com.example.projetofreelance.view

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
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
        buscarDadosUsuarioLogado() // Esta função agora também chama 'atualizarUI()'

        // Configura os cliques dos botões
        binding.btnDetalheAcao.setOnClickListener {
            // O clique deste botão agora depende do seu texto
            when(binding.btnDetalheAcao.text) {
                "Candidatar-se ao Projeto" -> candidatarAoProjeto()
                "Enviar Avaliação" -> enviarAvaliacao()
            }
        }

        binding.btnConcluirProjeto.setOnClickListener {
            concluirProjeto()
        }
    }

    private fun getProjetoIdDoIntent(): String? {
        return intent.getStringExtra("PROJETO_ID_EXTRA")
    }

    private fun getProjetoDoIntent(): Projeto? {
        // ... (código igual, getSerializableExtra)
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
            atualizarUI() // Atualiza a UI mesmo se não houver usuário
            return
        }

        db.collection("usuarios").document(idUsuarioLogado!!)
            .get()
            .addOnSuccessListener { document ->
                nomeUsuarioLogado = document.getString("nomeUsuario")
                atualizarUI() // Atualiza a UI DEPOIS de pegar os dados
            }
            .addOnFailureListener {
                atualizarUI() // Atualiza a UI mesmo se falhar
            }
    }

    private fun preencherDados(projeto: Projeto) {
        binding.tvDetalheTitulo.text = projeto.titulo
        binding.tvDetalheCliente.text = "Postado por: ${projeto.clienteNome}"
        binding.tvDetalheOrcamento.text = "R$ ${projeto.orcamento}"
        binding.chipDetalheStatus.text = projeto.status
        binding.tvDetalheDescricao.text = projeto.descricao

        // Preenche os dados da avaliação se já existirem
        if (projeto.avaliacaoNota != null) {
            mostrarBlocoAvaliacao(false) // Mostra o bloco, mas desabilitado
            binding.ratingBarAvaliacao.rating = projeto.avaliacaoNota
            binding.edtComentarioAvaliacao.setText(projeto.avaliacaoComentario)
        }
    }

    // ATUALIZADA - Lógica de visibilidade
    private fun atualizarUI() {
        if (projeto == null) return

        // Por padrão, esconde tudo
        binding.btnDetalheAcao.visibility = View.GONE
        binding.btnConcluirProjeto.visibility = View.GONE
        esconderBlocoAvaliacao()

        // --- LÓGICA RN03 ---

        // Caso 1: Usuário logado é o CLIENTE (dono do projeto)
        if (idUsuarioLogado == projeto!!.clienteId) {

            if (projeto!!.status == "Em andamento") {
                // Cliente pode concluir o projeto
                binding.btnConcluirProjeto.visibility = View.VISIBLE

            } else if (projeto!!.status == "Concluído") {
                if (projeto!!.avaliacaoNota == null) {
                    // Cliente pode avaliar (projeto concluído, sem avaliação)
                    mostrarBlocoAvaliacao(true) // Mostra e habilita
                    binding.btnDetalheAcao.text = "Enviar Avaliação"
                    binding.btnDetalheAcao.visibility = View.VISIBLE
                } else {
                    // Cliente já avaliou (mostra a avaliação, mas desabilitado)
                    mostrarBlocoAvaliacao(false)
                }
            }

            // Caso 2: Usuário logado é FREELANCER (e não é o dono)
        } else if (idUsuarioLogado != null) {

            if (projeto!!.status == "Proposta enviada") {
                // Freelancer pode se candidatar
                binding.btnDetalheAcao.text = "Candidatar-se ao Projeto"
                binding.btnDetalheAcao.visibility = View.VISIBLE

            } else if (projeto!!.status == "Em andamento" && projeto!!.freelancerId == idUsuarioLogado) {
                // É o freelancer deste projeto
                binding.btnDetalheAcao.text = "Você está neste projeto"
                binding.btnDetalheAcao.visibility = View.VISIBLE
                binding.btnDetalheAcao.isEnabled = false

            } else if (projeto!!.status == "Em andamento") {
                // Projeto já pego por outro freelancer
                binding.btnDetalheAcao.text = "Projeto em Andamento"
                binding.btnDetalheAcao.visibility = View.VISIBLE
                binding.btnDetalheAcao.isEnabled = false
            }
        }

        // Caso 3: Usuário não logado ou projeto concluído/avaliado
        if (projeto!!.status == "Concluído" && projeto!!.avaliacaoNota != null) {
            mostrarBlocoAvaliacao(false)
        }
    }

    // --- Funções Auxiliares de UI ---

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

    // --- Funções de Ação do Firestore ---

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
                // Atualiza o objeto local e a UI
                projeto = projeto?.copy(status = "Em andamento", freelancerId = idUsuarioLogado, freelancerNome = nomeUsuarioLogado)
                atualizarUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao aceitar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // --- NOVA FUNÇÃO ---
    private fun concluirProjeto() {
        val atualizacao = hashMapOf<String, Any>("status" to "Concluído")

        db.collection("projetos").document(projetoId!!)
            .update(atualizacao)
            .addOnSuccessListener {
                Toast.makeText(this, "Projeto marcado como concluído!", Toast.LENGTH_SHORT).show()
                projeto = projeto?.copy(status = "Concluído")
                atualizarUI() // A UI agora mostrará a opção de avaliar
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao concluir: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // --- NOVA FUNÇÃO ---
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
                atualizarUI() // A UI agora mostrará a avaliação (desabilitada)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao avaliar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}