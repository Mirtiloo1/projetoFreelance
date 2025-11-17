package com.example.projetofreelance.view

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projetofreelance.databinding.ActivityCriarProjetoBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.Date

class CriarProjetoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCriarProjetoBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var userId: String? = null
    private var nomeUsuario: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCriarProjetoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth
        db = Firebase.firestore

        buscarDadosDoCliente()

        binding.btnPublicarProjeto.setOnClickListener {
            validarEPublicar()
        }
    }

    private fun buscarDadosDoCliente() {
        userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Erro: Usuário não logado.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        db.collection("usuarios").document(userId!!)
            .get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    nomeUsuario = document.getString("nomeUsuario")
                } else {
                    Toast.makeText(this, "Erro ao buscar dados do usuário.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao buscar dados do usuário.", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun validarEPublicar() {
        val titulo = binding.edtTituloProjeto.text.toString().trim()
        val descricao = binding.edtDescProjeto.text.toString().trim()
        val orcamento = binding.edtOrcamentoProjeto.text.toString().trim()

        if (titulo.isEmpty() || descricao.isEmpty() || orcamento.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (nomeUsuario == null || userId == null) {
            Toast.makeText(this, "Erro ao identificar usuário. Tente novamente.", Toast.LENGTH_SHORT).show()
            return
        }

        val projeto = hashMapOf(
            "titulo" to titulo,
            "descricao" to descricao,
            "orcamento" to orcamento,
            "dataPublicacao" to Date(),
            "status" to "Proposta enviada",
            "clienteId" to userId,
            "clienteNome" to nomeUsuario,
            "freelancerId" to null,
            "freelancerNome" to null
        )

        db.collection("projetos")
            .add(projeto)
            .addOnSuccessListener { documentReference ->
                Log.d("CriarProjeto", "Projeto publicado com ID: ${documentReference.id}")
                Toast.makeText(this, "Projeto publicado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Log.w("CriarProjeto", "Erro ao publicar projeto", e)
                Toast.makeText(this, "Erro ao publicar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}