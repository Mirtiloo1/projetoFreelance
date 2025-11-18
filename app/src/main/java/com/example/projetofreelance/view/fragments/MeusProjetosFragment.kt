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
import com.example.projetofreelance.adapter.ProjetoItem
import com.example.projetofreelance.databinding.FragmentMeusProjetosBinding
import com.example.projetofreelance.model.Projeto
import com.example.projetofreelance.view.CriarProjetoActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MeusProjetosFragment : Fragment() {

    private var _binding: FragmentMeusProjetosBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val projetoAdapter = ProjetoAdapter()

    private var firestoreListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMeusProjetosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = Firebase.firestore
        auth = Firebase.auth

        setupRecyclerView()

        binding.fabAddProjeto.setOnClickListener {
            val intent = Intent(activity, CriarProjetoActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewMeusProjetos.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = projetoAdapter
        }
    }

    private fun startListeningToFirestore() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.w("MeusProjetos", "Usuário não logado!")
            return
        }

        // Remove listener antigo se existir
        firestoreListener?.remove()

        firestoreListener = db.collection("projetos")
            .whereEqualTo("clienteId", userId)
            .orderBy("dataPublicacao", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("MeusProjetos", "Erro ao escutar Firestore", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val projetos = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Projeto::class.java)?.let { projeto ->
                            ProjetoItem(doc.id, projeto)
                        }
                    }
                    projetoAdapter.submitList(projetos)

                    binding.tvEmptyMeusProjetos.visibility = if (projetos.isEmpty()) View.VISIBLE else View.GONE
                    binding.recyclerViewMeusProjetos.visibility = if (projetos.isEmpty()) View.GONE else View.VISIBLE
                } else {
                    projetoAdapter.submitList(emptyList())
                    binding.tvEmptyMeusProjetos.visibility = View.VISIBLE
                    binding.recyclerViewMeusProjetos.visibility = View.GONE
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