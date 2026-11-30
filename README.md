# Vinheria Agnello – Estoque (Android + Room)

App Android para gerenciar o estoque de vinhos e produtos relacionados da
**Vinheria Agnello**, com **persistência de dados local** usando a biblioteca
**Room** (SQLite dentro do celular).

Atividade da Fase 4 da FIAP – Capítulo 7: Persistência de dados locais.

## Funcionalidades (CRUD)

| Operação | No app |
|---|---|
| **Create** | Botão **"+ Novo produto"** abre um formulário de cadastro |
| **Read** | Lista de produtos em ordem alfabética, com preço em R$ e estoque |
| **Update** | Botões **+** (entrada) e **−** (saída) de estoque |
| **Delete** | Botão **Excluir**, com janela de confirmação |

Regras de negócio: nome e tipo obrigatórios, preço maior que zero e estoque
nunca negativo. Os dados continuam salvos depois de fechar o app.

## Tecnologias

- Kotlin
- Jetpack Compose (Material 3)
- Room 2.8 + KSP
- ViewModel + Flow (a lista se atualiza sozinha quando o banco muda)

## Estrutura

```
app/src/main/java/br/com/agnello/estoque/
├── data/
│   ├── Produto.kt            # Entidade (@Entity) → tabela "produtos"
│   ├── ProdutoDao.kt         # Operações de CRUD (@Dao)
│   └── VinheriaDatabase.kt   # Banco de dados Room (Singleton)
├── ui/
│   ├── ProdutoViewModel.kt   # Ponte entre a tela e o banco + regras
│   └── theme/                # Cores e fontes do app
└── MainActivity.kt           # Tela de estoque (Compose)
```

## Como executar

1. Abra a pasta do projeto no **Android Studio**.
2. Aguarde o **Gradle Sync**.
3. Escolha um emulador e clique em **Run ▶**.
4. Toque em **"Carregar vinhos de exemplo"** ou cadastre um produto.

## Módulo relacionado

O mesmo estoque também foi implementado em C# (.NET + Entity Framework Core + SQLite):
[vinheria-estoque-csharp](https://github.com/KellyReisLee/vinheria-estoque-csharp)
