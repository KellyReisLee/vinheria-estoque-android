package br.com.agnello.estoque.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "produtos")
data class Produto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nome: String,
    val tipo: String,
    val origem: String? = null,
    val descricao: String? = null,
    val preco: Double,
    val estoque: Int = 0,
    val ativo: Boolean = true
)