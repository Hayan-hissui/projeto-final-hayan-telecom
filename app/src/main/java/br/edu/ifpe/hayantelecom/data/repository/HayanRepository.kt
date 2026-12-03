/*
 * Hayan Telecom - App Android
 * Arquivo: HayanRepository.kt
 * Responsável: Alberto Vinicius e Gabriel Fernando / Dados
 * Descrição: Repositório centralizador de dados da Hayan Telecom. Gerencia o estado da sessão e expõe os Flows.
 */

package br.edu.ifpe.hayantelecom.data.repository

import br.edu.ifpe.hayantelecom.data.local.AppDatabase
import br.edu.ifpe.hayantelecom.data.remote.RetrofitClient
import br.edu.ifpe.hayantelecom.data.remote.mapper.toModel
import br.edu.ifpe.hayantelecom.model.Cliente
import br.edu.ifpe.hayantelecom.model.Cobranca
import br.edu.ifpe.hayantelecom.model.Plano
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext

class HayanRepository(private val database: AppDatabase) {

    // CHAVE SANDBOX ASAAS (Uso acadêmico)
    private val ASAAS_API_KEY = "\$aae.your_sandbox_key_here"

    // Estado do ID do usuário autenticado na sessão atual
    private val _clienteLogadoId = MutableStateFlow<String?>("c1")
    val clienteLogadoId = _clienteLogadoId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val clienteFlow: Flow<Cliente?> = _clienteLogadoId.flatMapLatest { id ->
        if (id != null) {
            database.clienteDao().getClienteById(id)
        } else {
            database.clienteDao().getCliente()
        }
    }

    val planoFlow: Flow<Plano?> = database.planoDao().getPlano()

    @OptIn(ExperimentalCoroutinesApi::class)
    val cobrancasFlow: Flow<List<Cobranca>> = _clienteLogadoId.flatMapLatest { id ->
        if (id != null) {
            database.cobrancaDao().getCobrancasByCliente(id)
        } else {
            database.cobrancaDao().getAllCobrancas()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val cobrancaPendenteFlow: Flow<Cobranca?> = _clienteLogadoId.flatMapLatest { id ->
        if (id != null) {
            database.cobrancaDao().getCobrancaPendenteByCliente(id)
        } else {
            database.cobrancaDao().getCobrancaPendente()
        }
    }

    suspend fun getCobrancaById(id: String): Cobranca? = withContext(Dispatchers.IO) {
        database.cobrancaDao().getCobrancaById(id)
    }

    /**
     * Sincroniza as cobranças da API Asaas com o banco local.
     */
    suspend fun sincronizarCobrancasRemotas(customerId: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.asaasApi.getPayments(ASAAS_API_KEY, customerId)
            if (response.isSuccessful) {
                val asaasData = response.body()?.data ?: emptyList()
                val cobrancas = asaasData.map { it.toModel() }
                
                // Atualiza localmente
                if (cobrancas.isNotEmpty()) {
                    database.cobrancaDao().insertCobrancas(cobrancas)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro na API: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun popularDadosIniciaisSeNecessario() = withContext(Dispatchers.IO) {
        val clienteExistente = clienteFlow.firstOrNull()
        if (clienteExistente == null) {
            val clientePadrao = Cliente(
                id = "c1",
                nome = "Jorge Silva",
                email = "jorge@hayantelecom.com.br",
                cpf = "123.456.789-00",
                codigoCliente = "HT-001284",
                endereco = "Rua das Telecomunicações, 100 - Recife, PE",
                senha = "1234"
            )
            database.clienteDao().insertCliente(clientePadrao)
        }

        val planoExistente = planoFlow.firstOrNull()
        if (planoExistente == null) {
            val planoPadrao = Plano(
                id = "p1",
                nome = "Hayan Fibra Ultra 500 Mega",
                velocidade = "500 Mbps Download / 250 Mbps Upload",
                valorMensalidade = 99.90,
                status = "ATIVO"
            )
            database.planoDao().insertPlano(planoPadrao)
        }

        val cobrancasExistentes = cobrancasFlow.firstOrNull()
        if (cobrancasExistentes.isNullOrEmpty()) {
            val listaCobrancas = listOf(
                Cobranca(
                    id = "cob_101",
                    clienteId = "c1",
                    valor = 99.90,
                    dataVencimento = "15/12/2026",
                    status = "EM_ABERTO",
                    codigoBoleto = "23793.38128 60000.123456 7 8900000009990",
                    descricao = "Mensalidade Dezembro/2026 - 500 Mega"
                ),
                Cobranca(
                    id = "cob_100",
                    clienteId = "c1",
                    valor = 99.90,
                    dataVencimento = "15/11/2026",
                    status = "PAGO",
                    codigoBoleto = "23793.38128 60000.123456 7 8900000009980",
                    descricao = "Mensalidade Novembro/2026 - 500 Mega"
                ),
                Cobranca(
                    id = "cob_099",
                    clienteId = "c1",
                    valor = 99.90,
                    dataVencimento = "15/10/2026",
                    status = "PAGO",
                    codigoBoleto = "23793.38128 60000.123456 7 8900000009970",
                    descricao = "Mensalidade Outubro/2026 - 500 Mega"
                )
            )
            database.cobrancaDao().insertCobrancas(listaCobrancas)
        }
    }

    suspend fun insertCliente(cliente: Cliente) = withContext(Dispatchers.IO) {
        database.clienteDao().insertCliente(cliente)
        _clienteLogadoId.value = cliente.id
    }

    suspend fun updateCliente(cliente: Cliente) = withContext(Dispatchers.IO) {
        database.clienteDao().updateCliente(cliente)
    }

    suspend fun deleteCliente(cliente: Cliente) = withContext(Dispatchers.IO) {
        database.clienteDao().deleteCliente(cliente)
    }

    suspend fun getClienteById(id: String): Flow<Cliente?> = withContext(Dispatchers.IO) {
        database.clienteDao().getClienteById(id)
    }

    suspend fun getClienteByEmail(email: String): Cliente? = withContext(Dispatchers.IO) {
        database.clienteDao().getClienteByEmail(email)
    }

    suspend fun getClienteByCpf(cpf: String): Cliente? = withContext(Dispatchers.IO) {
        database.clienteDao().getClienteByCpf(cpf)
    }

    suspend fun autenticar(emailOrCpf: String, senha: String): Boolean = withContext(Dispatchers.IO) {
        val cliente = database.clienteDao().getClienteByEmail(emailOrCpf)
            ?: database.clienteDao().getClienteByCpf(emailOrCpf)
        
        val sucesso = cliente != null && cliente.senha == senha
        if (sucesso && cliente != null) {
            _clienteLogadoId.value = cliente.id
        }
        sucesso
    }

    fun logout() {
        _clienteLogadoId.value = null
    }

    suspend fun simularPagamento(cobrancaId: String): Boolean = withContext(Dispatchers.IO) {
        val cobranca = database.cobrancaDao().getCobrancaById(cobrancaId) ?: return@withContext false
        val cobrancaPaga = cobranca.copy(status = "PAGO")
        database.cobrancaDao().insertCobranca(cobrancaPaga)
        true
    }
}
