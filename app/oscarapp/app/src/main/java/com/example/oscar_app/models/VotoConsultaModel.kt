package com.example.oscar_app.models

data class VotoConsultaModel(
    val nome: String?,
    val filme: ItemVoto?,
    val diretor: ItemVoto?
)

data class ItemVoto(
    val id: String?,
    val nome: String?
)
