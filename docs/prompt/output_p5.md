# Relatório de Atividade P5 — Os Quatro Estados da Tela
**Projeto:** Hayan Telecom

## Objetivo da Atividade
Implementar o tratamento robusto de estados (Carregando, Vazio, Erro e Sucesso) na tela principal do aplicativo Hayan Telecom, garantindo que o usuário sempre tenha feedback visual e possibilidade de recuperação em caso de falhas.

---

## Estrutura Encontrada
- **Interface:** `HomeScreen.kt` recebia dados diretamente via parâmetros passados pelo `NavGraph`.
- **Dados:** `HayanRepository` provê `Flows` do Room para Cliente, Plano e Cobranças.
- **Navegação:** O `NavGraph` gerenciava a coleta de estados do repositório de forma descentralizada.

---

## Etapa 1 — HAYAN: UiState e ViewModel
**Responsável:** Hayan Matheus

Nesta etapa, centralizei a lógica de estado da tela principal em um ViewModel dedicado, seguindo o padrão recomendado pelo Google para Jetpack Compose.

### Arquivos Criados
1. `app/src/main/java/br/edu/ifpe/hayantelecom/ui/features/home/HomeUiState.kt`
   - **O que faz:** Define a estrutura de dados para os 4 estados da tela.
   - **Por que existe:** Para permitir que a UI reaja de forma atômica e previsível a diferentes cenários de dados.
   - **O que quebraria:** A `HomeScreen` não teria uma forma padronizada de tratar erros ou estados vazios.

2. `app/src/main/java/br/edu/ifpe/hayantelecom/ui/features/home/HomeViewModel.kt`
   - **O que faz:** Coordena a busca de dados e transforma os resultados do repositório em `HomeUiState`.
   - **Por que existe:** Separa a lógica de negócio da interface e garante que o estado persista a mudanças de configuração.
   - **O que quebraria:** A tela principal ficaria sobrecarregada com lógica de tratamento de erro e carregamento manual.

### Arquivos Modificados
1. `app/src/main/res/values/strings.xml`
   - Adicionadas mensagens amigáveis em português para todos os estados.

### Funcionamento dos Quatro Estados
- **Carregando:** Emitido imediatamente ao iniciar o ViewModel ou ao chamar `carregar()`.
- **Vazio:** Emitido quando o `Cliente` retornado pelo repositório é nulo (usuário não identificado).
- **Erro:** Capturado via `try/catch`. Distingue entre erros de rede (`IOException`) e falhas internas, exibindo mensagens claras sem termos técnicos.
- **Sucesso:** Emitido assim que os dados do Room são coletados e combinados com sucesso.

### Explicação da Implementação
Utilizei `StateFlow` para expor o estado e `viewModelScope` para garantir que as corrotinas de busca de dados sejam canceladas se o ViewModel for destruído. A função `carregar()` permite que a Etapa 2 (Alberto) implemente o botão "Tentar novamente" facilmente.

### Possíveis Limitações
- A sincronização remota (`sincronizarCobrancasRemotas`) atualmente depende de uma chave de API fictícia no repositório, o que facilitará os testes de sabotagem de rede na Etapa 3.

---
*(Aguardando conclusão das próximas etapas)*
