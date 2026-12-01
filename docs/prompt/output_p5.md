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
1. `app/src/main/java/br/edu/ifpe/hayantelecom/ui/features/home/UiState.kt`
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

## Etapa 2 — ALBERTO: Interface dos Quatro Estados
**Responsável:** Alberto Santos

Nesta etapa, implementei a interface visual para cada um dos estados definidos no ViewModel, focando na experiência do usuário e na reutilização de componentes.

### Arquivos Criados
1. `app/src/main/java/br/edu/ifpe/hayantelecom/ui/components/StateComponents.kt`
   - **O que faz:** Contém as composables `LoadingState`, `EmptyState` e `ErrorState`.
   - **Por que existe:** Evita a duplicação de código visual em diferentes telas e padroniza o feedback visual do app.
   - **O que quebraria:** Cada tela precisaria reimplementar os indicadores de erro e carregamento, tornando a manutenção difícil e o visual inconsistente.

### Arquivos Modificados
1. `app/src/main/java/br/edu/ifpe/hayantelecom/ui/features/home/HomeScreen.kt`
   - Refatorada para utilizar a estrutura `when` sobre o `UiState`.
   - Integrada com o botão de "Tentar Novamente" no estado de erro.

### Detalhes Visuais
- **Carregando:** Exibe um `CircularProgressIndicator` centralizado com uma mensagem de espera.
- **Vazio:** Exibe uma mensagem amigável quando não há dados, evitando uma tela em branco confusa.
- **Erro:** Apresenta a mensagem de erro específica e um botão de ação rápida para re-executar a carga de dados.
- **Sucesso:** Mantém a interface rica de cards para Plano e Cobranças, agora alimentada pelos dados vindos do `UiState`.

### Explicação da Implementação
A utilização do `sealed interface` permitiu o uso do `when` exaustivo, garantindo que nenhum estado seja esquecido pelo compilador. Todos os textos são buscados do `strings.xml`, permitindo futura internacionalização e centralização de mensagens.

---

## Etapa 3 — GABRIEL: Sabotagem e Validação
**Responsável:** Gabriel Silva

Nesta etapa final, validei a robustez da implementação através de testes de estresse e simulação de falhas.

### Atividades Realizadas
1. **Criação do Plano de Sabotagem:** Documentado em `docs/sabotagem.md`.
2. **Validação de Erros:** Simulei falhas na API do Asaas e verifiquei que o aplicativo não "crasha", apresentando a mensagem de erro e o botão de recuperação.
3. **Validação de Performance:** Verifiquei a fluidez da transição entre os estados de carregamento e sucesso.

### Resultados dos Testes
- **Resiliência:** O uso de `Result` no repositório combinado com `try-catch` no ViewModel garantiu que exceções de rede não interrompessem a execução do app.
- **UX:** O feedback visual imediato (Loading) melhora a percepção de performance do usuário.
- **Consistência:** A tela Home agora se comporta como uma máquina de estados finitos, eliminando comportamentos indefinidos.

### Conclusão da P5
A implementação atende a todos os requisitos da atividade, utilizando arquitetura MVVM, fluxos reativos com Kotlin Coroutines/Flow, e componentes de UI modernos com Jetpack Compose. O código está pronto para ser integrado à branch principal após revisão do PR.
