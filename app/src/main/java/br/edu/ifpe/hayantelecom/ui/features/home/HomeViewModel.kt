/*
 * Hayan Telecom - App Android
 * Arquivo: HomeViewModel.kt
 * Responsável: Hayan / UiState e ViewModel
 * Por que existe: Gerencia a lógica de negócio e o estado da UI para a tela principal, integrando com o repositório.
 * O que quebraria se fosse removido: A HomeScreen perderia sua fonte de dados e a capacidade de reagir aos estados de erro, carregamento e sucesso de forma isolada da navegação.
 */

package br.edu.ifpe.hayantelecom.ui.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.hayantelecom.data.repository.HayanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.IOException

class HomeViewModel(private val repository: HayanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Carregando)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Carregando

            try {
                // Sincroniza dados remotos antes de observar os fluxos locais
                repository.sincronizarCobrancasRemotas()

                // Combina os fluxos do repositório para formar o estado da Home
                combine(
                    repository.clienteFlow,
                    repository.planoFlow,
                    repository.cobrancaPendenteFlow
                ) { cliente, plano, cobrancaPendente ->
                    if (cliente == null) {
                        HomeUiState.Vazio
                    } else {
                        HomeUiState.Sucesso(
                            cliente = cliente,
                            plano = plano,
                            cobrancaPendente = cobrancaPendente
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }

            } catch (e: IOException) {
                _uiState.value = HomeUiState.Erro("Erro de conexão. Verifique sua internet.")
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Erro("Ocorreu um erro inesperado ao carregar os dados.")
            }
        }
    }
}
