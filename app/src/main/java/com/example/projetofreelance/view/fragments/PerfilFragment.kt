package com.example.projetofreelance.view.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.projetofreelance.databinding.FragmentPerfilBinding
import com.example.projetofreelance.view.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class PerfilFragment : Fragment() {
    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        inicializarFirebase()
        carregarDadosDoUsuario()
        configurarListeners()
    }

    private fun inicializarFirebase() {
        auth = Firebase.auth
        db = Firebase.firestore

        val user = auth.currentUser
        if (user == null) {
            fazerLogout()
        } else {
            userId = user.uid
        }
    }

    private fun carregarDadosDoUsuario() {
        binding.tvEmailPerfil.text = auth.currentUser?.email ?: "Email não encontrado"

        db.collection("usuarios").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    binding.edtNomePerfil.setText(document.getString("nomeUsuario"))
                    binding.edtHabilidades.setText(document.getString("habilidades"))
                    binding.edtBio.setText(document.getString("bio"))
                } else {
                    Log.w("PerfilFragment", "Documento do usuário não encontrado")
                }
            }
            .addOnFailureListener { e ->
                Log.e("PerfilFragment", "Erro ao carregar dados", e)
                Toast.makeText(context, "Erro ao carregar dados", Toast.LENGTH_SHORT).show()
            }
    }

    private fun configurarListeners() {
        binding.btnSalvarPerfil.setOnClickListener {
            salvarDadosDoPerfil()
        }
        binding.btnLogout.setOnClickListener {
            fazerLogout()
        }
    }

    private fun salvarDadosDoPerfil() {
        val nome = binding.edtNomePerfil.text.toString().trim()
        val habilidades = binding.edtHabilidades.text.toString().trim()
        val bio = binding.edtBio.text.toString().trim()

        if (nome.isEmpty()) {
            Toast.makeText(context, "O nome não pode ficar vazio", Toast.LENGTH_SHORT).show()
            return
        }

        val dadosAtualizados = hashMapOf<String, Any>(
            "nomeUsuario" to nome,
            "habilidades" to habilidades,
            "bio" to bio
        )

        db.collection("usuarios").document(userId)
            .update(dadosAtualizados)
            .addOnSuccessListener {
                Toast.makeText(context, "Perfil atualizado com sucesso!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Erro ao atualizar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fazerLogout() {
        auth.signOut()

        val intent = Intent(activity, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.finish()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}