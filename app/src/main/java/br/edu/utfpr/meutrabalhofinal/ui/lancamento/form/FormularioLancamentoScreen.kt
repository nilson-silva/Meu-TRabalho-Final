package br.edu.utfpr.meutrabalhofinal.ui.lancamento.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.utfpr.meutrabalhofinal.R
import br.edu.utfpr.meutrabalhofinal.data.TipoLancamentoEnum
import br.edu.utfpr.meutrabalhofinal.ui.lancamento.form.composables.*
import br.edu.utfpr.meutrabalhofinal.ui.shared.composables.Carregando
import br.edu.utfpr.meutrabalhofinal.ui.shared.composables.ErroAoCarregar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FormularioLancamentoScreen(
    modifier: Modifier = Modifier,
    onVoltarPressed: () -> Unit,
    viewModel: FormularioLancamentoViewModel = viewModel(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    var mostrarConfirmacaoExclusao by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.state.lancamentoPersistidaOuRemovida) {
        if (viewModel.state.lancamentoPersistidaOuRemovida) {
            onVoltarPressed()
        }
    }

    val errorMessage = viewModel.state.codigoMensagem
        .takeIf { it > 0 }
        ?.let { stringResource(it) }

    LaunchedEffect(snackbarHostState, errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMensagemExibida()
        }
    }

    val contentModifier: Modifier = modifier.fillMaxSize()

    if (viewModel.state.carregando) {
        Carregando(modifier = contentModifier)
    } else if (viewModel.state.erroAoCarregar) {
        ErroAoCarregar(
            modifier = contentModifier,
            onTryAgainPressed = viewModel::carregarLancamento
        )
    } else {
        Scaffold(
            modifier = contentModifier,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AppBar(
                    lancamentoNovo = viewModel.state.lancamentoNovo,
                    processando = viewModel.state.salvando || viewModel.state.excluindo,
                    onVoltarPressed = onVoltarPressed,
                    onSalvarPressed = viewModel::salvarLancamento,
                    onExcluirPressed = { mostrarConfirmacaoExclusao = true }
                )
            }
        ) { paddingValues ->
            FormContent(
                modifier = Modifier.padding(paddingValues),
                processando = viewModel.state.salvando || viewModel.state.excluindo,
                descricao = viewModel.state.descricao,
                data = viewModel.state.data,
                valor = viewModel.state.valor,
                paga = viewModel.state.paga,
                tipo = viewModel.state.tipo,
                onDescricaoAlterada = viewModel::onDescricaoAlterada,
                // Corrigido: Agora passa o LocalDate para o ViewModel
                onDataAlterada = { novaData -> viewModel.onDataAlterada(novaData) },
                onValorAlterado = viewModel::onValorAlterado,
                onStatusPagamentoAlterado = viewModel::onStatusPagamentoAlterado,
                onTipoAlterado = viewModel::onTipoAlterado
            )
        }
    }

    if (mostrarConfirmacaoExclusao) {
        ConfirmacaoDialog(
            titulo = stringResource(R.string.atencao),
            mensagem = stringResource(R.string.confirmar_exclusao),
            onConfirmar = {
                viewModel.removerLancamento()
                mostrarConfirmacaoExclusao = false
            },
            onCancelar = { mostrarConfirmacaoExclusao = false }
        )
    }
}

@Composable
fun ConfirmacaoDialog(
    titulo: String,
    mensagem: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    TODO("Not yet implemented")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(
    modifier: Modifier = Modifier,
    lancamentoNovo: Boolean,
    processando: Boolean,
    onVoltarPressed: () -> Unit,
    onSalvarPressed: () -> Unit,
    onExcluirPressed: () -> Unit
) {
    TopAppBar(
        modifier = modifier.fillMaxWidth(),
        title = {
            Text(if (lancamentoNovo) stringResource(R.string.novo_lancamento)
            else stringResource(R.string.editar_lancamento))
        },
        navigationIcon = {
            IconButton(onClick = onVoltarPressed) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.voltar)
                )
            }
        },
        actions = {
            if (processando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(60.dp).padding(16.dp),
                    strokeWidth = 2.dp
                )
            } else {
                if (!lancamentoNovo) {
                    IconButton(onClick = onExcluirPressed) {
                        Icon(Icons.Filled.Delete, stringResource(R.string.excluir))
                    }
                }
                IconButton(onClick = onSalvarPressed) {
                    Icon(Icons.Filled.Check, stringResource(R.string.salvar))
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
            navigationIconContentColor = MaterialTheme.colorScheme.primary,
            actionIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun FormContent(
    modifier: Modifier = Modifier,
    processando: Boolean,
    descricao: CampoFormulario,
    data: CampoFormulario,
    valor: CampoFormulario,
    paga: CampoFormulario,
    tipo: CampoFormulario,
    onDescricaoAlterada: (String) -> Unit,
    onDataAlterada: (LocalDate) -> Unit, // Alterado para LocalDate
    onValorAlterado: (String) -> Unit,
    onStatusPagamentoAlterado: (String) -> Unit,
    onTipoAlterado: (String) -> Unit
) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        val formTextFieldModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)

        FormTextField(
            modifier = formTextFieldModifier,
            label = stringResource(R.string.descricao),
            value = descricao.valor,
            errorMessageCode = descricao.codigoMensagemErro,
            onValueChanged = onDescricaoAlterada,
            trailingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, null) },
            keyboardCapitalization = KeyboardCapitalization.Words,
            enabled = !processando
        )

        FormTextField(
            modifier = formTextFieldModifier,
            label = stringResource(R.string.valor),
            value = valor.valor,
            errorMessageCode = valor.codigoMensagemErro,
            onValueChanged = onValorAlterado,
            trailingIcon = { Icon(Icons.Filled.AttachMoney, null) },
            keyboardType = KeyboardType.Number,
            enabled = !processando
        )

        FormDatePicker(
            modifier = formTextFieldModifier,
            label = stringResource(R.string.data),
            value = try {
                LocalDate.parse(data.valor, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            } catch (e: Exception) {
                LocalDate.now()
            },
            errorMessageCode = data.codigoMensagemErro,
            onValueChanged = onDataAlterada,
            enabled = !processando
        )

        val checkOptionsModifier = Modifier.padding(vertical = 8.dp)

        FormCheckbox(
            modifier = checkOptionsModifier,
            label = stringResource(R.string.paga),
            checked = paga.valor.toBoolean(),
            onCheckChanged = { onStatusPagamentoAlterado(it.toString()) },
            enabled = !processando
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            FormRadioButton(
                modifier = Modifier.weight(1f),
                value = TipoLancamentoEnum.DESPESA,
                groupValue = TipoLancamentoEnum.valueOf(tipo.valor),
                onValueChanged = { onTipoAlterado(it.toString()) },
                label = stringResource(R.string.despesa),
                enabled = !processando
            )
            FormRadioButton(
                modifier = Modifier.weight(1f),
                value = TipoLancamentoEnum.RECEITA,
                groupValue = TipoLancamentoEnum.valueOf(tipo.valor),
                onValueChanged = { onTipoAlterado(it.toString()) },
                label = stringResource(R.string.receita),
                enabled = !processando
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun FormContentPreview() {
    MeuTrabalhoFinalTheme {
        FormContent(
            processando = false,
            descricao = CampoFormulario(),
            data = CampoFormulario(valor = "04/04/2026"),
            valor = CampoFormulario(),
            paga = CampoFormulario(),
            tipo = CampoFormulario(TipoLancamentoEnum.RECEITA.toString()),
            onDescricaoAlterada = {},
            onDataAlterada = {},
            onValorAlterado = {},
            onStatusPagamentoAlterado = {},
            onTipoAlterado = {}
        )
    }
}