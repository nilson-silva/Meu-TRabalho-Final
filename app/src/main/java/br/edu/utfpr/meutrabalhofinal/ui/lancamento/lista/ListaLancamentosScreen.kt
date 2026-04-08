package br.edu.utfpr.meutrabalhofinal.ui.lancamento.lista

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.edu.utfpr.meutrabalhofinal.R
import br.edu.utfpr.meutrabalhofinal.data.Lancamento
import br.edu.utfpr.meutrabalhofinal.data.TipoLancamentoEnum
import br.edu.utfpr.meutrabalhofinal.ui.shared.composables.Carregando
import br.edu.utfpr.meutrabalhofinal.ui.shared.composables.ErroAoCarregar
import br.edu.utfpr.meutrabalhofinal.utils.calcularProjecao
import br.edu.utfpr.meutrabalhofinal.utils.calcularSaldo
import br.edu.utfpr.meutrabalhofinal.utils.formatar
import java.math.BigDecimal

val CorDespesa = Color(0xFFCF5355)
val CorReceita = Color(0xFF00984E)

@Composable
fun ListaLancamentosScreen(
    modifier: Modifier = Modifier,
    onAdicionarPressed: () -> Unit,
    onLancamentoPressed: (Lancamento) -> Unit,
    viewModel: ListaLancamentosViewModel = viewModel()
) {
    val contentModifier: Modifier = modifier.fillMaxSize()

    if (viewModel.state.carregando) {
        Carregando(modifier = contentModifier)
    } else if (viewModel.state.erroAoCarregar) {
        ErroAoCarregar(
            modifier = contentModifier,
            onTryAgainPressed = viewModel::carregarLancamentos,
        )
    } else {
        Scaffold(
            modifier = contentModifier,
            topBar = { AppBar(onAtualizarPressed = viewModel::carregarLancamentos) },
            bottomBar = { BottomBar(lancamentos = viewModel.state.lancamentos) },
            floatingActionButton = {
                FloatingActionButton(onClick = onAdicionarPressed) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.adicionar)
                    )
                }
            }
        ) { paddingValues ->
            val modifierWithPadding = Modifier.padding(paddingValues)
            if (viewModel.state.lancamentos.isEmpty()) {
                ListaVazia(modifier = modifierWithPadding.fillMaxSize())
            } else {
                List(
                    modifier = modifierWithPadding,
                    lancamentos = viewModel.state.lancamentos,
                    onLancamentoPressed = onLancamentoPressed
                )
            }
        }
    }
}

@Composable
private fun List(
    modifier: Modifier = Modifier,
    lancamentos: List<Lancamento>,
    onLancamentoPressed: (Lancamento) -> Unit
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(lancamentos) { lancamento ->
            val isDespesa = lancamento.tipo == TipoLancamentoEnum.DESPESA
            val corItem = if (isDespesa) CorDespesa else CorReceita
            val iconeStatus = if (lancamento.paga) Icons.Filled.ThumbUp else Icons.Filled.ThumbDownOffAlt
            val valorParaExibir = if (isDespesa) lancamento.valor.negate() else lancamento.valor

            ListItem(
                modifier = Modifier.clickable { onLancamentoPressed(lancamento) },
                leadingContent = {
                    Icon(
                        imageVector = iconeStatus,
                        contentDescription = null,
                        tint = corItem,
                        modifier = Modifier.size(32.dp)
                    )
                },
                headlineContent = {
                    Text(
                        text = lancamento.descricao,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                supportingContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = lancamento.data.formatar())
                        Text(
                            text = valorParaExibir.formatar(),
                            color = corItem,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
        }
    }
}

@Composable
private fun BottomBar(
    modifier: Modifier = Modifier,
    lancamentos: List<Lancamento>
) {
    val saldo = lancamentos.calcularSaldo()
    val previsao = lancamentos.calcularProjecao()

    Column(
        modifier = modifier
            .background(color = MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 10.dp),
    ) {
        Totalizador(
            titulo = stringResource(R.string.saldo),
            valor = saldo,
            textColor = if (saldo < BigDecimal.ZERO) CorDespesa else CorReceita
        )
        Totalizador(
            titulo = stringResource(R.string.previsao),
            valor = previsao,
            textColor = if (previsao < BigDecimal.ZERO) CorDespesa else CorReceita
        )
    }
}

@Composable
fun Totalizador(
    modifier: Modifier = Modifier,
    titulo: String,
    valor: BigDecimal,
    textColor: Color
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            text = titulo,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.size(10.dp))
        Text(
            modifier = Modifier.width(120.dp),
            textAlign = TextAlign.End,
            text = valor.formatar(),
            color = textColor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(
    modifier: Modifier = Modifier,
    onAtualizarPressed: () -> Unit
) {
    TopAppBar(
        title = { Text(stringResource(R.string.lancamentos)) },
        colors = TopAppBarDefaults.topAppBarColors(
            titleContentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        actions = {
            IconButton(onClick = onAtualizarPressed) {
                Icon(Icons.Filled.Refresh, stringResource(R.string.atualizar))
            }
        }
    )
}

@Composable
private fun ListaVazia(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.lista_vazia_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.lista_vazia_subtitle), style = MaterialTheme.typography.titleSmall)
    }
}