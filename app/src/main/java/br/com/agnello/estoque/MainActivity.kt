package br.com.agnello.estoque
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.agnello.estoque.data.Produto
import br.com.agnello.estoque.ui.ProdutoViewModel
import br.com.agnello.estoque.ui.theme.VinheriaEstoqueTheme

class MainActivity : ComponentActivity() {

    // Chama o garçom (ViewModel) para esta tela
    private val viewModel: ProdutoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VinheriaEstoqueTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TelaEstoque(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// A tela inteira
@Composable
fun TelaEstoque(viewModel: ProdutoViewModel, modifier: Modifier = Modifier) {
    // R - READ: "escuta" a lista do banco. Mudou o banco? A tela se redesenha sozinha!
    val produtos by viewModel.produtos.collectAsState(initial = emptyList())

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Estoque da Vinheria Agnello", style = MaterialTheme.typography.headlineSmall)
        Text("${produtos.size} produtos cadastrados")

        if (produtos.isEmpty()) {
            Button(onClick = { carregarExemplos(viewModel) }) {
                Text("Carregar vinhos de exemplo")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(produtos) { produto ->
                CartaoProduto(produto)
            }
        }
    }
}

// O cartão de UM produto
@Composable
fun CartaoProduto(produto: Produto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(produto.nome, style = MaterialTheme.typography.titleMedium)
            Text("${produto.tipo} · ${produto.origem ?: "-"}")
            Text("R$ ${produto.preco} · Estoque: ${produto.estoque}")
        }
    }
}

// Cadastra 3 vinhos de exemplo usando o garçom
fun carregarExemplos(viewModel: ProdutoViewModel) {
    viewModel.cadastrar("Catena Malbec", "Tinto", "Argentina", 189.0, 12)
    viewModel.cadastrar("Quinta da Aveleda", "Branco", "Portugal", 79.9, 30)
    viewModel.cadastrar("Chandon Brut Rosé", "Espumante", "Brasil", 119.9, 4)
}