package br.edu.utfpr.meutrabalhofinal.ui.lancamento.lista

import br.edu.utfpr.meutrabalhofinal.data.Lancamento

data class ListaLancamentosState(
    val carregando: Boolean = false,
    val erroAoCarregar: Boolean = false,
    val lancamentos: List<Lancamento> = listOf()
)