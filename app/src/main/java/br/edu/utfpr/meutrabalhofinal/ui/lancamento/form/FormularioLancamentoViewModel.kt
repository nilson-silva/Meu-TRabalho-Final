package br.edu.utfpr.meutrabalhofinal.ui.lancamento.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import br.edu.utfpr.meutrabalhofinal.R
import br.edu.utfpr.meutrabalhofinal.data.LancamentoDatasource
import br.edu.utfpr.meutrabalhofinal.ui.Arguments
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.text.get
import kotlin.text.toIntOrNull

class FormularioLancamentoViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val idLancamento: Int = savedStateHandle
        .get<String>(Arguments.ID_LANCAMENTO)
        ?.toIntOrNull() ?: 0

    var state: FormularioLancamentoState by mutableStateOf(FormularioLancamentoState(idLancamento = idLancamento))
        private set

    init {
        if (state.idLancamento > 0) {
            carregarLancamento()
        }
    }

    fun carregarLancamento() {
        state = state.copy(carregando = true, erroAoCarregar = false)
        val lancamento = LancamentoDatasource.instance.carregar(state.idLancamento)

        state = if (lancamento == null) {
            state.copy(carregando = false, erroAoCarregar = true)
        } else {
            state.copy(
                carregando = false,
                lancamento = lancamento,
                descricao = state.descricao.copy(valor = lancamento.descricao),
                data = state.data.copy(valor = lancamento.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
                valor = state.valor.copy(valor = lancamento.valor.toString()),
                paga = state.paga.copy(valor = lancamento.paga.toString()),
                tipo = state.tipo.copy(valor = lancamento.tipo.name)
            )
        }
    }

    fun onDescricaoAlterada(novaDescricao: String) {
        state = state.copy(
            descricao = state.descricao.copy(
                valor = novaDescricao,
                codigoMensagemErro = if (novaDescricao.isBlank()) R.string.descricao_obrigatoria else 0
            )
        )
    }
    fun onValorAlterado(novoValor: String) {
        // Aceita apenas se for vazio (para apagar) ou se for um número válido
        val valorLimpo = novoValor.replace(",", ".")
        if (valorLimpo.isEmpty() || valorLimpo.toDoubleOrNull() != null) {
            state = state.copy(
                valor = state.valor.copy(
                    valor = novoValor,
                    codigoMensagemErro = 0
                )
            )
        }
    }
    fun onDataAlterada(novaData: LocalDate) {
        val dataString = novaData.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        state = state.copy(
            data = state.data.copy(valor = dataString, codigoMensagemErro = 0)
        )
    }

    fun onStatusPagamentoAlterado(novoStatus: String) {
        state = state.copy(paga = state.paga.copy(valor = novoStatus))
    }

    fun onTipoAlterado(novoTipo: String) {
        state = state.copy(tipo = state.tipo.copy(valor = novoTipo))
    }

    fun salvarLancamento() {
        if (formularioValido()) {
            state = state.copy(salvando = true)
            try {
                // 1. Tratamento do Valor (Troca vírgula por ponto e converte com segurança)
                val valorLimpo = state.valor.valor.replace(",", ".")
                val valorFinal = valorLimpo.toBigDecimalOrNull() ?: java.math.BigDecimal.ZERO

                // 2. Tratamento da Data (Usa o formatador correto para converter a String da tela)
                val formatador = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
                val dataFinal = java.time.LocalDate.parse(state.data.valor, formatador)

                // 3. Cria o objeto de lançamento
                val lancamento = state.lancamento.copy(
                    descricao = state.descricao.valor,
                    data = dataFinal,
                    valor = valorFinal,
                    paga = state.paga.valor.toBoolean(),
                    tipo = br.edu.utfpr.meutrabalhofinal.data.TipoLancamentoEnum.valueOf(state.tipo.valor)
                )

                // 4. Salva no Datasource
                br.edu.utfpr.meutrabalhofinal.data.LancamentoDatasource.instance.salvar(lancamento)

                state = state.copy(
                    salvando = false,
                    lancamentoPersistidaOuRemovida = true
                )
            } catch (e: Exception) {
                state = state.copy(salvando = false, codigoMensagem = br.edu.utfpr.meutrabalhofinal.R.string.erro_ao_salvar)
                e.printStackTrace()
            }
        }
    }

    private fun formularioValido(): Boolean {
        val descErro = if (state.descricao.valor.isBlank()) R.string.descricao_obrigatoria else 0
        val valorNum = state.valor.valor.replace(",", ".").toDoubleOrNull() ?: 0.0
        val valorErro = if (valorNum <= 0) R.string.valor_obrigatorio else 0

        state = state.copy(
            descricao = state.descricao.copy(codigoMensagemErro = descErro),
            valor = state.valor.copy(codigoMensagemErro = valorErro)
        )

        return descErro == 0 && valorErro == 0
    }

    fun removerLancamento() {
       state = state.copy(excluindo = true)
        LancamentoDatasource.instance.remover(state.lancamento)
        state = state.copy(excluindo = false, lancamentoPersistidaOuRemovida = true)
    }

    fun onMensagemExibida() {
        state = state.copy(codigoMensagem = 0)
    }

}