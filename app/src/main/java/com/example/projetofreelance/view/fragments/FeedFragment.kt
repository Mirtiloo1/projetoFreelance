package com.example.projetofreelance.view.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projetofreelance.adapter.ProjetoAdapter
import com.example.projetofreelance.adapter.ProjetoItem
import com.example.projetofreelance.databinding.FragmentFeedBinding
import com.example.projetofreelance.model.Projeto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FeedFragment : Fragment() {
    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val projetoAdapter = ProjetoAdapter()

    private var firestoreListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = Firebase.firestore
        auth = Firebase.auth

        setupRecyclerView()

    }
    private fun setupRecyclerView() {
        binding.recyclerViewFeed.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = projetoAdapter
        }
    }

    private fun startListeningToFirestore() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.w("FeedFragment", "Usuário não logado, feed vazio.")
            return
        }

        firestoreListener?.remove()

        firestoreListener = db.collection("projetos")
            .whereNotEqualTo("clienteId", userId)
            .orderBy("clienteId")
            .orderBy("dataPublicacao", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FeedFragment", "Erro ao escutar Firestore", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val projetos = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Projeto::class.java)?.let { projeto ->
                            ProjetoItem(doc.id, projeto)
                        }
                    }
                    projetoAdapter.submitList(projetos)

                    binding.tvEmptyFeed.visibility = if (projetos.isEmpty()) View.VISIBLE else View.GONE
                    binding.recyclerViewFeed.visibility = if (projetos.isEmpty()) View.GONE else View.VISIBLE
                } else {
                    projetoAdapter.submitList(emptyList())
                    binding.tvEmptyFeed.visibility = View.VISIBLE
                    binding.recyclerViewFeed.visibility = View.GONE
                }
            }
    }

    override fun onStart() {
        super.onStart()
        startListeningToFirestore()
    }

    override fun onStop() {
        super.onStop()
        firestoreListener?.remove()
        firestoreListener = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        firestoreListener?.remove()
        firestoreListener = null
        _binding = null
    }
}