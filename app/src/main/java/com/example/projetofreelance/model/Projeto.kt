package com.example.projetofreelance.model

import java.io.Serializable
import java.util.Date

data class Projeto(
    val titulo: String = "",
    val descricao: String = "",
    val orcamento: String = "",
    val dataPublicacao: Date? = null,
    val status: String = "",
    val clienteId: String = "",
    val clienteNome: String = "",
    val freelancerId: String? = null,
    val freelancerNome: String? = null,
    val avaliacaoNota: Float? = null,
    val avaliacaoComentario: String? = null
) : Serializable