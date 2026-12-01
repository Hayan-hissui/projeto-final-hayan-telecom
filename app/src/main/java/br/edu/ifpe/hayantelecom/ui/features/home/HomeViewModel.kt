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
import br.edu.ifpe.hayantelecom.R
import br.edu.ifpe.hayantelecom.data.repository.HayanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.IOException

class HomeViewModel(private val repository: HayanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Carregando)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var carregarJob: Job? = null

    init {
        carregar()
    }

    fun carregar() {
        carregarJob?.cancel()
        carregarJob = viewModelScope.launch {
            _uiState.value = UiState.Carregando

            try {
                val result = repository.sincronizarCobrancasRemotas()
                
                if (result.isFailure) {
                    val exception = result.exceptionOrNull()
                    if (exception is IOException) {
                        _uiState.value = UiState.Erro(R.string.home_error_connection)
                        return@launch
                    } else {
                        _uiState.value = UiState.Erro(R.string.home_error_generic)
                        return@launch
                    }
                }

                // Se a sincronização (ou tentativa) passou, observamos o banco local (SSOT)
                combine(
                    repository.clienteFlow,
                    repository.planoFlow,
                    repository.cobrancaPendenteFlow
                ) { cliente, plano, cobrancaPendente ->
                    if (cliente == null) {
                        UiState.Vazio
                    } else {
                        UiState.Sucesso(
                            cliente = cliente,
                            plano = plano,
                            cobrancaPendente = cobrancaPendente
                        )
                    }
                }.collect { state ->
                    _uiState.value = state
                }

            } catch (e: Exception) {
                _uiState.value = UiState.Erro(R.string.home_error_generic)
            }
        }
    }
}
