package br.edu.utfpr.meutrabalhofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.edu.utfpr.meutrabalhofinal.ui.AppLancamentos
import br.edu.utfpr.meutrabalhofinal.ui.theme.MeuTrabalhoFinalTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MeuTrabalhoFinalTheme {
                AppLancamentos()
            }
        }
    }
}