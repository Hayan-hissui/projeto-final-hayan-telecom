/*
 * Hayan Telecom - App Android
 * Arquivo: HomeUiState.kt
 * Responsável: Hayan / UiState e ViewModel
 * Por que existe: Define os quatro estados da tela principal (Carregando, Vazio, Erro, Sucesso) para garantir uma UI reativa e robusta.
 * O que quebraria se fosse removido: A HomeScreen não conseguiria representar os estados de carregamento ou erro de forma padronizada, violando os requisitos da Atividade P5.
 */

package br.edu.ifpe.hayantelecom.ui.features.home

import br.edu.ifpe.hayantelecom.model.Cliente
import br.edu.ifpe.hayantelecom.model.Cobranca
import br.edu.ifpe.hayantelecom.model.Plano

sealed interface HomeUiState {
    object Carregando : HomeUiState
    object Vazio : HomeUiState
    data class Erro(val mensagem: String) : HomeUiState
    data class Sucesso(
        val cliente: Cliente,
        val plano: Plano?,
        val cobrancaPendente: Cobranca?
    ) : HomeUiState
}
