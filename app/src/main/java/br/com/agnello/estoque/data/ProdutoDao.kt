package br.com.agnello.estoque.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdutoDao {

    // C - CREATE: cadastrar
    @Insert
    suspend fun inserir(produto: Produto)

    // R - READ: ler todos, em ordem alfabética
    @Query("SELECT * FROM produtos ORDER BY nome")
    fun listarTodos(): Flow<List<Produto>>

    // R - READ: ler um só, pelo número
    @Query("SELECT * FROM produtos WHERE id = :id")
    suspend fun buscarPorId(id: Int): Produto?

    // U - UPDATE: alterar
    @Update
    suspend fun atualizar(produto: Produto)

    // D - DELETE: apagar
    @Delete
    suspend fun excluir(produto: Produto)
}