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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment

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

    // Memória da tela: o formulário está aberto ou fechado?
    var mostrarFormulario by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Estoque da Vinheria Agnello", style = MaterialTheme.typography.headlineSmall)
        Text("${produtos.size} produtos cadastrados")

        Button(onClick = { mostrarFormulario = !mostrarFormulario }) {
            Text(if (mostrarFormulario) "Fechar formulário" else "+ Novo produto")
        }

        if (mostrarFormulario) {
            FormularioProduto(
                viewModel = viewModel,
                aoSalvar = { mostrarFormulario = false }
            )
        }

        if (produtos.isEmpty()) {
            Button(onClick = { carregarExemplos(viewModel) }) {
                Text("Carregar vinhos de exemplo")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(produtos, key = { it.id }) { produto ->
                CartaoProduto(produto, viewModel)
            }
        }
    }
}

// O cartão de UM produto, com os botões de Update (+ / −) e Delete (Excluir)
@Composable
fun CartaoProduto(produto: Produto, viewModel: ProdutoViewModel) {
    // Memória: a janela "Tem certeza?" está aberta?
    var confirmarExclusao by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(produto.nome, style = MaterialTheme.typography.titleMedium)
            Text("${produto.tipo} · ${produto.origem ?: "-"}")
            Text("${formatarPreco(produto.preco)} · Estoque: ${produto.estoque}")

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // U - UPDATE: saída de 1 unidade (venda)
                OutlinedButton(onClick = { viewModel.mudarEstoque(produto, -1) }) {
                    Text("−")
                }
                // U - UPDATE: entrada de 1 unidade (reposição)
                OutlinedButton(onClick = { viewModel.mudarEstoque(produto, +1) }) {
                    Text("+")
                }
                // D - DELETE: pede confirmação antes de apagar
                TextButton(onClick = { confirmarExclusao = true }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    // Janela de confirmação da exclusão
    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir produto") },
            text = { Text("Deseja excluir \"${produto.nome}\" do estoque?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.excluir(produto)
                    confirmarExclusao = false
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            }
        )
    }
}

// Cadastra 3 vinhos de exemplo usando o garçom
fun carregarExemplos(viewModel: ProdutoViewModel) {
    viewModel.cadastrar("Catena Malbec", "Tinto", "Argentina", 189.0, 12)
    viewModel.cadastrar("Quinta da Aveleda", "Branco", "Portugal", 79.9, 30)
    viewModel.cadastrar("Chandon Brut Rosé", "Espumante", "Brasil", 119.9, 4)
}

// C - CREATE: formulário de cadastro
@Composable
fun FormularioProduto(viewModel: ProdutoViewModel, aoSalvar: () -> Unit) {
    // Uma "caixinha de memória" para cada campo
    var nome by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var origem by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }
    var estoque by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Novo produto", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = nome, onValueChange = { nome = it },
                label = { Text("Nome") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tipo, onValueChange = { tipo = it },
                label = { Text("Tipo (Tinto, Branco, Acessório...)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = origem, onValueChange = { origem = it },
                label = { Text("Origem (opcional)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = preco, onValueChange = { preco = it },
                label = { Text("Preço (ex.: 89,90)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = estoque, onValueChange = { estoque = it },
                label = { Text("Quantidade em estoque") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Mensagem de erro em vermelho (só aparece se houver erro)
            if (erro.isNotEmpty()) {
                Text(erro, color = MaterialTheme.colorScheme.error)
            }

            Button(onClick = {
                val deuCerto = viewModel.cadastrar(
                    nome, tipo, origem,
                    preco.replace(",", ".").toDoubleOrNull(),
                    estoque.toIntOrNull()
                )
                if (deuCerto) {
                    aoSalvar()
                } else {
                    erro = "Confira: nome e tipo são obrigatórios, o preço deve ser maior que zero e o estoque não pode ser negativo."
                }
            }) {
                Text("Salvar")
            }
        }
    }
}

// Transforma 79.9 em "R$ 79,90"
fun formatarPreco(valor: Double): String {
    val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    return formato.format(valor)
}
