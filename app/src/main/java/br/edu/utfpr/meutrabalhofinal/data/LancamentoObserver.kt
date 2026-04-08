package br.edu.utfpr.meutrabalhofinal.data
interface LancamentosObserver {
    fun onUpdate(lancamentosAtualizados: List<Lancamento>)
}