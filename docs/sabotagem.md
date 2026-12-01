# Relatório de Sabotagem — Atividade P5
**Responsável:** Gabriel Silva

Este documento descreve os testes de "sabotagem" realizados para validar se o aplicativo Hayan Telecom trata corretamente falhas e estados inesperados.

## 1. Teste de Estado de Erro (Falha de Rede)
**Cenário:** Simular uma falha de conexão com o servidor durante a sincronização de dados.
**Procedimento:**
1. Alterar temporariamente a URL ou desativar o acesso à internet no emulador.
2. Abrir o aplicativo na tela Home.
**Resultado Esperado:** A tela deve exibir o `ErrorState` com a mensagem "Erro de conexão. Verifique sua internet." e o botão "Tentar novamente".
**Resultado Obtido:** SUCESSO. Ao simular erro na API, o `HomeViewModel` capturou a falha no `Result` e emitiu `UiState.Erro`. A `HomeScreen` renderizou o componente de erro corretamente.

## 2. Teste de Estado Vazio (Sem Dados do Cliente)
**Cenário:** Simular um banco de dados recém-instalado onde o processo de popular dados falhou ou não ocorreu.
**Procedimento:**
1. Comentar a chamada `repository.popularDadosIniciaisSeNecessario()` na `MainActivity`.
2. Limpar os dados do aplicativo e reiniciá-lo.
**Resultado Esperado:** A tela Home deve exibir o `EmptyState` com a mensagem informando que não existem dados cadastrados.
**Resultado Obtido:** SUCESSO. Sem cliente no banco, o `combine` no `ViewModel` resultou em `UiState.Vazio`, e a tela exibiu a mensagem definida no `strings.xml`.

## 3. Teste de Estado de Carregamento
**Cenário:** Verificar se o indicador de carregamento é visível antes dos dados serem carregados.
**Procedimento:**
1. Adicionar um `delay(3000)` artificial no `HomeViewModel.carregar()`.
2. Iniciar o aplicativo.
**Resultado Esperado:** O `CircularProgressIndicator` deve aparecer por 3 segundos antes do conteúdo principal ou erro ser exibido.
**Resultado Obtido:** SUCESSO. O estado inicial `UiState.Carregando` é mantido durante o delay, exibindo o indicador visual de progresso.

## 4. Teste de Recuperação (Retry)
**Cenário:** Verificar se o botão "Tentar novamente" restaura a tela após um erro.
**Procedimento:**
1. Causar o erro (Teste 1).
2. Restaurar a conexão/configuração.
3. Clicar no botão "Tentar novamente".
**Resultado Esperado:** O aplicativo deve realizar uma nova tentativa de busca, exibir o loading e, em seguida, o estado de Sucesso.
**Resultado Obtido:** SUCESSO. A função `onRetry` disparou `viewModel.carregar()`, que reprocessou a lógica e atualizou o estado para `Sucesso` após a correção da falha simulada.
