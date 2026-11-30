package br.com.agnello.estoque.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.agnello.estoque.data.Produto
import br.com.agnello.estoque.data.VinheriaDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ProdutoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = VinheriaDatabase.getInstance(application).produtoDao()

    // R - READ: a lista de produtos, que se atualiza sozinha
    val produtos: Flow<List<Produto>> = dao.listarTodos()

    // C - CREATE: cadastrar (devolve false se os dados forem inválidos)
    fun cadastrar(nome: String, tipo: String, origem: String, preco: Double?, estoque: Int?): Boolean {
        if (nome.isBlank() || tipo.isBlank()) return false
        if (preco == null || preco <= 0) return false
        if (estoque == null || estoque < 0) return false

        val novo = Produto(
            nome = nome.trim(),
            tipo = tipo.trim(),
            origem = origem.trim().ifBlank { null },
            preco = preco,
            estoque = estoque
        )
        viewModelScope.launch {
            dao.inserir(novo)
        }
        return true
    }

    // U - UPDATE: entrada (+1) ou saída (-1) de estoque
    fun mudarEstoque(produto: Produto, quantidade: Int) {
        val novoEstoque = produto.estoque + quantidade
        if (novoEstoque < 0) return   // estoque nunca fica negativo
        viewModelScope.launch {
            dao.atualizar(produto.copy(estoque = novoEstoque))
        }
    }

    // D - DELETE: excluir
    fun excluir(produto: Produto) {
        viewModelScope.launch {
            dao.excluir(produto)
        }
    }
}