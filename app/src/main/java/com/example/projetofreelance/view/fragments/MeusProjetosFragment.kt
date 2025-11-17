package com.example.projetofreelance.view.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projetofreelance.adapter.ProjetoAdapter
import com.example.projetofreelance.databinding.FragmentMeusProjetosBinding
import com.example.projetofreelance.model.Projeto
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MeusProjetosFragment : Fragment() {

    private var _binding: FragmentMeusProjetosBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var projetoAdapter: ProjetoAdapter // Corrigido de "fraseirom"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMeusProjetosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = Firebase.firestore
        auth = Firebase.auth
        setupRecyclerViewEBuscarDados()
    }

    private fun setupRecyclerViewEBuscarDados() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.w("MeusProjetos", "Usuário não logado!")
            return
        }

        // Query correta para esta tela (SÓ os seus)
        val query: Query = db.collection("projetos")
            .whereEqualTo("clienteId", userId)
            .orderBy("dataPublicacao", Query.Direction.DESCENDING)

        val options: FirestoreRecyclerOptions<Projeto> = FirestoreRecyclerOptions.Builder<Projeto>()
            .setQuery(query, Projeto::class.java)
            .build()

        projetoAdapter = ProjetoAdapter(options)
        binding.recyclerViewMeusProjetos.adapter = projetoAdapter
        binding.recyclerViewMeusProjetos.layoutManager = LinearLayoutManager(context)

        // --- CORREÇÃO DO CRASH ---
        // A linha abaixo foi REMOVIDA para evitar a chamada dupla
        // projetoAdapter.startListening()
    }

    override fun onStart() {
        super.onStart()
        if (::projetoAdapter.isInitialized) {
            projetoAdapter.startListening() // Correto
        }
    }

    override fun onStop() {
        super.onStop()
        if (::projetoAdapter.isInitialized) {
            projetoAdapter.stopListening() // Correto
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}