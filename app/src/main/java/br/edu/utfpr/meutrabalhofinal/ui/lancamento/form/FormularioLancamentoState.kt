package br.edu.utfpr.meutrabalhofinal.ui.lancamento.form

import br.edu.utfpr.meutrabalhofinal.data.Lancamento
import br.edu.utfpr.meutrabalhofinal.data.TipoLancamentoEnum
import java.time.LocalDate

data class CampoFormulario(
    val valor: String = "",
    val codigoMensagemErro: Int = 0
) {
    val contemErro: Boolean get() = codigoMensagemErro > 0
    val valido: Boolean get() = !contemErro
}

data class FormularioLancamentoState(
    val idLancamento: Int = 0,
    val carregando: Boolean = false,
    val lancamento: Lancamento = Lancamento(),
    val erroAoCarregar: Boolean = false,
    val salvando: Boolean = false,
    val mostrarDialogConfirmacao: Boolean = false,
    val excluindo: Boolean = false,
    val lancamentoPersistidaOuRemovida: Boolean = false,
    val codigoMensagem: Int = 0,
    val descricao: CampoFormulario = CampoFormulario(),
    val data: CampoFormulario = CampoFormulario(LocalDate.now().toString()),
    val valor: CampoFormulario = CampoFormulario(),
    val paga: CampoFormulario = CampoFormulario(),
    val tipo: CampoFormulario = CampoFormulario(TipoLancamentoEnum.DESPESA.toString()) // Adicionada vírgula aqui
) {
    val lancamentoNovo: Boolean get() = idLancamento <= 0

    val formularioValido: Boolean get() = descricao.valido &&
            data.valido &&
            valor.valido &&
            paga.valido &&
            tipo.valido
}