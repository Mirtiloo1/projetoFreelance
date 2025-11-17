package com.example.projetofreelance.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.projetofreelance.databinding.ActivityCadastrarBinding

class CadastrarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCadastrarBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastrarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth
        db = Firebase.firestore

        binding.btnCadastrarFinal.setOnClickListener {
            validarECadastrar()
        }
    }
    private fun validarECadastrar() {
        val email = binding.edtEmailCad.text.toString().trim()
        val usuario = binding.edtUsuarioCad.text.toString().trim()
        val senha = binding.edtSenhaCad.text.toString().trim()
        val confirmaSenha = binding.edtConfirmaSenhaCad.text.toString().trim()

        if (email.isEmpty() || usuario.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (senha.length < 6) {
            Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres.", Toast.LENGTH_SHORT).show()
            return
        }

        if (senha != confirmaSenha) {
            Toast.makeText(this, "As senhas não conferem.", Toast.LENGTH_SHORT).show()
            return
        }
        auth.createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("CADASTRO", "Usuário criado no Auth com sucesso.")
                    val firebaseUser = auth.currentUser
                    salvarDadosUsuario(firebaseUser!!.uid, usuario, email)
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)

                } else {
                    Log.w("CADASTRO", "Falha ao criar usuário:", task.exception)
                    Toast.makeText(baseContext, "Falha no cadastro: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun salvarDadosUsuario(userId: String, nomeUsuario: String, email: String) {
        val userData = hashMapOf(
            "uid" to userId,
            "nomeUsuario" to nomeUsuario,
            "email" to email
        )
        db.collection("usuarios").document(userId)
            .set(userData)
            .addOnSuccessListener {
                Log.d("FIRESTORE", "Dados do usuário salvos no Firestore!")


                Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
            .addOnFailureListener { e ->
                Log.w("FIRESTORE", "Erro ao salvar dados do usuário", e)
                Toast.makeText(this, "Erro ao salvar dados: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}