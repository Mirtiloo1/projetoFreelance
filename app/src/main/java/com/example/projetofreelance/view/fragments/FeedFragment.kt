package com.example.projetofreelance.view.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projetofreelance.adapter.ProjetoAdapter
import com.example.projetofreelance.databinding.FragmentFeedBinding
import com.example.projetofreelance.model.Projeto
import com.example.projetofreelance.view.CriarProjetoActivity
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FeedFragment : Fragment() {
    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var projetoAdapter: ProjetoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = Firebase.firestore
        auth = Firebase.auth
        setupRecyclerViewEBuscarDados()

        binding.fabAddProjeto.setOnClickListener {
            val intent = Intent(activity, CriarProjetoActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerViewEBuscarDados() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.w("FeedFragment", "Usuário não logado, feed vazio.")
            return
        }

        // Query para mostrar projetos que NÃO são do usuário logado
        val query: Query = db.collection("projetos")
            .whereNotEqualTo("clienteId", userId)
            .orderBy("clienteId")
            .orderBy("dataPublicacao", Query.Direction.DESCENDING)

        val options: FirestoreRecyclerOptions<Projeto> = FirestoreRecyclerOptions.Builder<Projeto>()
            .setQuery(query, Projeto::class.java)
            .build()

        projetoAdapter = ProjetoAdapter(options)

        binding.recyclerViewFeed.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewFeed.adapter = projetoAdapter

        // --- CORREÇÃO DO CRASH ---
        // A linha abaixo foi REMOVIDA para evitar a chamada dupla
        // projetoAdapter.startListening()
    }

    override fun onStop() {
        super.onStop()
        if (::projetoAdapter.isInitialized) {
            projetoAdapter.stopListening() // Correto
        }
    }

    override fun onStart() {
        super.onStart()
        if (::projetoAdapter.isInitialized) {
            projetoAdapter.startListening() // Correto (este é o único lugar)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}