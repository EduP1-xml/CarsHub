# Ajustes da aplicação — plano de ação

> **Diretriz do usuário:** nenhuma linha de código é implementada sem autorização explícita, nem depois de o plano ser aprovado. Aguardar o comando "pode implementar" (ou equivalente).

> **Status geral (10/12/2026):** os três itens estão implementados e commitados na branch `EduardosCode`.
>
> | Item | Commit | Data |
> |---|---|---|
> | 1. Mecânico: página "Serviços ofertados" | 248b996 | 28/11/2026 |
> | 2. Mostrar/ocultar senha | 4e5875e | 29/11/2026 |
> | 3. Catálogo de carros (FIPE), seta de voltar global e ajustes de linguagem | 6e95cc3 | 05/12/2026 |

---

## 1. Mecânico — página "Serviços Ofertados"

> **Status:** implementado e commitado em 2026-11-28 (248b996). Teste: `ServicosOfertadosMecanicoIntegrationTest`.

### Contexto
Hoje os serviços do mecânico (`Mecanico.servicos`, tabela `ServicosOfertados_Mecanico`) são escolhidos no cadastro e editados em **Meu Perfil → Dados** (PUT/PATCH `/mecanicos/perfil`). Problemas:

- O GET `/mecanicos/perfil` (`PerfilUsuarioDTO`) **não devolve os serviços**, então a tela abre tudo desmarcado e o mecânico não vê o que oferta.
- A elegibilidade de um chamado é uma **foto tirada na criação** (`ServicoMecanico.mecanicosElegiveis`, em `ServicoMecanicoService.resolverMecanicosElegiveis`). O painel "Chamados disponíveis" lê essa lista, então mudar os serviços hoje não afeta nenhum chamado já aberto.

### Decisões tomadas com o usuário
- Novo item na navbar do mecânico: **"Serviços ofertados"**, com página própria. A edição **sai** de Meu Perfil.
- **API própria:** `GET` e `PUT /api/carshub/mecanicos/servicos-ofertados`. O campo `servicosOfertados` sai dos DTOs de perfil (PUT/PATCH).
- **Bloqueio:** se o mecânico tem qualquer serviço **PENDENTE ou CHEGOU**, ele **não pode** alterar os serviços. Um **pop-up** avisa e explica que a alteração só é liberada sem serviço ativo.
- **Recálculo dos chamados abertos** (status `SOLICITADO` ou `PROPOSTA`), **só para este mecânico**; os demais não são afetados:
  - **Sai** da lista de compatíveis dos chamados que **deixou de cobrir** (o chamado pede algum serviço que ele desmarcou).
  - **Continua** nos que ainda cobre.
  - **Entra** nos chamados abertos que **passou a cobrir por completo** (todos os serviços pedidos estão na nova lista).
- **Propostas:** só são **apagadas** as propostas dele que ainda aguardam o colecionador (`status == PROPOSTA`, `s.mecanico == ele`) **em chamados que ele deixou de cobrir**. O chamado volta para `SOLICITADO`, como no "recusar". As propostas em chamados que ele **ainda cobre permanecem** na rede, então quem só acrescenta serviços não perde nenhuma proposta. Propostas dos outros mecânicos não mudam.
- **Confirmação em duas etapas ao salvar:**
  1. Primeiro o mecânico vê as **métricas da troca** (calculadas pelo backend sem gravar nada): quantos chamados abertos deixará de ver, quantos passará a ver e quantas propostas suas serão retiradas.
  2. Depois vem uma segunda confirmação: **"Tem certeza que quer fazer as alterações?"**, com os botões **SIM** e **NÃO**. Só o SIM grava.
- **Corrida entre salvar e aceitar proposta:** fechada com trava pessimista na linha do mecânico (seção "Trava contra corrida").

### Regras
| Situação ao salvar | Resultado |
|---|---|
| Algum serviço PENDENTE/CHEGOU | **Bloqueado** (erro de regra de negócio + pop-up no front) |
| Lista vazia | **Bloqueado** (`@NotEmpty`, igual ao cadastro) |
| Chamado SOLICITADO/PROPOSTA que ele perdeu | sai de `mecanicosElegiveis`; se a proposta dele estiver aberta ali → devolvida à rede |
| Chamado SOLICITADO/PROPOSTA que ele ainda cobre | sem mudança |
| Chamado SOLICITADO/PROPOSTA que ele passou a cobrir | entra em `mecanicosElegiveis` |
| Chamado PENDENTE/CHEGOU/FINALIZADO de outros | intocado (a lista só é histórico ali) |
| Chamados criados depois | usam a lista nova normalmente (`buscarCompativeisComTodos`) |

`quantidadePropostas` **não** é decrementado quando a proposta é devolvida (mesma regra N14 do "recusar": a proposta existiu).

### Backend

**Novos DTOs** (`models/dtos/perfis/` ou `models/dtos/mecanicos/`):
- `ServicosOfertadosMecanicoDTO(List<ServicosOfertados> servicosOfertados, boolean possuiServicoAtivo)`: resposta do GET. O front usa a flag para abrir o pop-up e travar os checkboxes.
- `ServicosOfertadosPutDTO(@NotEmpty List<ServicosOfertados> servicosOfertados)`: corpo do PUT.
- `ImpactoServicosOfertadosDTO(List<ServicosOfertados> servicosOfertados, int chamadosRemovidos, int chamadosAdicionados, int propostasRetiradas)`: resposta da **simulação** (métricas mostradas antes da confirmação) e também do PUT (resultado real, usado no toast).

**`MecanicoController`**
- `GET /servicos-ofertados` → `servicoMecanico.buscarServicosOfertados(id)`.
- `POST /servicos-ofertados/simulacao` (`@Valid ServicosOfertadosPutDTO`) → `servicoMecanico.simularServicosOfertados(id, dados)`. Não grava nada. É POST porque leva a lista no corpo.
- `PUT /servicos-ofertados` (`@Valid`) → `servicoMecanico.atualizarServicosOfertados(id, dados)`.

**`MecanicoComServicoAtivoException`** (nova) → **409** no `GlobalException`. O front abre o pop-up de bloqueio quando recebe esse 409, tanto na simulação quanto no PUT.

**`MecanicoService`**
- `buscarServicosOfertados`: devolve a lista atual e `possuiServicoAtivo` (`countByMecanico_IdAndStatusIn(id, [PENDENTE, CHEGOU]) > 0`).
- `simularServicosOfertados` (`@Transactional(readOnly = true)`): valida o bloqueio e devolve as três contagens usando as **mesmas consultas** do recálculo, só que com `count`, sem alterar nada.
- `atualizarServicosOfertados` (`@Transactional`):
  1. Busca o mecânico **com trava** (`travarPorId`, ver abaixo) e verifica o bloqueio por serviço ativo → `MecanicoComServicoAtivoException("Você tem serviço em andamento… finalize-o para alterar os serviços ofertados.")`.
  2. Remove duplicados da lista e grava em `mecanico.setServicos(...)`.
  3. Delega o recálculo a `ServicoMecanicoService.recalcularRedeDoMecanico(idMecanico, novosServicos)`. Recebe o **id**, não a entidade: os `UPDATE`s em massa limpam o contexto, então a entidade carregada antes deixaria de valer.
- As métricas da simulação são uma foto do momento. Se algum chamado abrir ou fechar entre a simulação e o SIM, o PUT devolve os números reais, e o toast mostra esses.
- Remove o tratamento de `servicosOfertados` de `substituirPerfil` e `atualizarPerfilCondicional`.

**`ServicoMecanicoService.recalcularRedeDoMecanico`** (fica onde já mora a regra de elegibilidade):
1. **Perdidos:** chamados `SOLICITADO/PROPOSTA` em que ele é elegível e que pedem algum serviço fora da nova lista.
2. Para os perdidos em `PROPOSTA` com `mecanico == ele` → `devolverParaRede(id, SOLICITADO, PROPOSTA)` (query que já existe). Fazer **antes** de mexer nas coleções, porque as queries `@Modifying` limpam o contexto (`clearAutomatically`).
3. Remove o mecânico de `mecanicosElegiveis` dos perdidos.
4. **Ganhos:** chamados `SOLICITADO/PROPOSTA` em que ele **não** é elegível e cujos serviços estão **todos** na nova lista → adiciona o mecânico.
5. Devolve as três contagens e registra a troca **no log** (`log.info` com os serviços novos e as três contagens). Não foi criado registro de auditoria.

**`ServicoMecanicoRepository`**: duas consultas JPQL novas:
- `buscarAbertosElegiveisNaoCobertos(idMecanico, statuses, novosServicos)`: `JOIN s.mecanicosElegiveis m WHERE m.id = :id AND s.status IN :st AND EXISTS (SELECT x FROM ServicoMecanico s2 JOIN s2.servicos x WHERE s2 = s AND x NOT IN :novos)`.
- `buscarAbertosNaoElegiveisCobertos(idMecanico, statuses, novosServicos)`: `s.status IN :st AND NOT EXISTS (… m.id = :id) AND NOT EXISTS (… x NOT IN :novos)`.

**DTOs de perfil**: tirar `servicosOfertados` de `PerfilMecanicoPutDTO` e `PerfilMecanicoPatchDTO`. O cadastro (`CadastroIndividualDTO`/`CadastroService`) **continua igual**.

### Frontend

- **`api/mecanicos.ts`** (novo): `buscarServicosOfertados()` e `atualizarServicosOfertados(lista)`.
- **`types/api.ts`**: tipos dos três DTOs novos; tirar `servicosOfertados` de `PerfilMecanicoPutDTO`/`PatchDTO`.
- **`pages/Mecanico/ServicosOfertados.tsx`** (novo):
  - Carrega via GET e mostra os chips já **marcados** com os serviços atuais (reaproveita `OPCOES_SERVICOS_OFERTADOS` / `LABEL_SERVICOS_OFERTADOS` e o visual de chips do cadastro).
  - `possuiServicoAtivo` → abre o pop-up (`components/Modal.tsx`, título "Alteração bloqueada") ao entrar na página e deixa chips e botão **desabilitados**, com o link "Ver minha fila" (`/meus-servicos`).
  - Botão "Salvar" desabilitado se nada mudou ou a lista está vazia.
  - **Fluxo do "Salvar":**
    1. Chama `POST /simulacao` e abre o **modal de métricas**: "Você passará a ver **N** chamados abertos, deixará de ver **M** e **P** proposta(s) sua(s) aguardando resposta serão retiradas". Também lista os serviços marcados e desmarcados. Botões **Continuar** e **Cancelar**.
    2. Em Continuar, abre o **modal de confirmação**: "Tem certeza que quer fazer as alterações?", com **SIM** e **NÃO**. NÃO fecha sem gravar e mantém as marcações na tela.
    3. Em SIM, chama o `PUT`. Sucesso → toast com o resultado real e a tela recarrega a lista salva.
  - 409 de bloqueio (simulação ou PUT, se um serviço ficou ativo depois de abrir a tela) → fecha os modais e abre o pop-up de bloqueio.
- **`App.tsx`**: rota `/servicos-ofertados` com `ExigirAuth` + `ExigirPerfil` (predicado novo `mecanico`: `PRESTADOR_SERVICO` + `tipoPrestadorServico === 'MECANICO'`).
- **`components/NavBar.tsx`**: link "Serviços ofertados" no bloco `mecanico` (depois de "Minha fila").
- **`pages/Perfil/AbaDados.tsx`**: tirar o bloco de chips do mecânico, o estado `servicosOfertados`, a validação "lista não pode ser vazia" e o envio no PUT/PATCH.

### Trava contra corrida (salvar × aceitar/enviar proposta)
**Problema:** o colecionador pode aceitar uma proposta do mecânico (PROPOSTA → PENDENTE) entre a checagem de bloqueio e a gravação. O mecânico ficaria com um serviço ativo que já não cobre. O mesmo vale para ele enviar uma proposta, em outra aba, num chamado que está perdendo.

**Solução:** as três operações travam a **mesma linha** (o registro do mecânico) com `SELECT … FOR UPDATE` no início da transação. Quem chega primeiro executa; a outra espera o commit e então enxerga o estado já atualizado.

- **`MecanicoRepository.travarPorId(UUID id)`**: `@Lock(LockModeType.PESSIMISTIC_WRITE)`. No MySQL/InnoDB isso vira `SELECT … FOR UPDATE` com a espera máxima **padrão do MySQL** (`innodb_lock_wait_timeout = 50 s`). Sem hint de timeout: o Hibernate 7.4 ignora `jakarta.persistence.lock.timeout` positivo no MySQL (verificado no bytecode e medido).
- **Salvar serviços** (`atualizarServicosOfertados`): trava o mecânico **antes** de contar os serviços ativos.
- **Aceitar proposta** (`ServicoMecanicoService.aceitarProposta`): depois de ler o chamado e ver que está em PROPOSTA, trava `servico.getMecanico()` **antes** do `UPDATE` PROPOSTA → PENDENTE.
- **Enviar proposta** (`enviarProposta`): troca `buscarEValidarMecanico` por uma versão com trava, antes de `exigirMecanicoElegivel`.

**Como os casos se resolvem:**
| Quem pega a trava primeiro | O que a outra operação vê quando é liberada |
|---|---|
| Salvar serviços | Aceitar: a proposta já foi devolvida (status SOLICITADO), então o `UPDATE` condicional afeta 0 linhas e cai na mensagem que já existe, "A solicitação mudou de estado… atualize a tela". Enviar: ele já saiu dos elegíveis, então dá o erro de "não está disponível para você". |
| Aceitar proposta | Salvar: encontra 1 serviço PENDENTE e é bloqueado (409 → pop-up). |
| Enviar proposta | Salvar: a proposta já existe. Se o chamado for um dos perdidos, ela é devolvida à rede normalmente. |

**Detalhes:**
- **Ordem de travas igual nos três fluxos** (primeiro o mecânico, depois os chamados), então não há deadlock entre eles.
- **Reforço no aceite:** acrescentar `AND s.mecanico = :mecanico` ao `UPDATE` de `aceitarProposta`. Assim o colecionador nunca aceita, sem querer, a proposta de **outro** mecânico que tenha entrado no lugar entre a leitura da tela e o clique.
- **Timeout:** a trava é liberada assim que a transação que a detém termina (medido: ~3 s de espera quando a outra transação durou 3 s). Os 50 s são só o teto. Se estourar (erro MySQL 1205, medido em 50.020 ms), o Spring lança `PessimisticLockingFailureException` e um handler no `GlobalException` devolve **409** com "Operação concorrente em andamento, tente novamente em instantes."
- **Custo:** a trava dura só a transação (milissegundos) e afeta apenas o mesmo mecânico. Outros mecânicos e colecionadores não esperam.
- O fluxo do guincho não muda (o ajuste é só do mecânico).

### Verificação
1. Mecânico A (Freios + Suspensão) e B (Freios). Chamado X pede Freios; Y pede Freios + Suspensão; Z pede Troca de óleo.
2. A desmarca Suspensão → some de Y, continua em X; B não muda.
3. A marca Troca de óleo → passa a ver Z em "Chamados disponíveis" sem precisar de chamado novo.
4. A envia proposta em Y e depois desmarca Suspensão → Y volta para SOLICITADO, sem proposta; o colecionador não vê mais a proposta.
4b. A envia proposta em X e depois **acrescenta** Troca de óleo → a proposta em X **continua**; a métrica de "propostas retiradas" mostra 0.
4c. Fluxo do Salvar: o modal de métricas mostra os mesmos números que o toast final; NÃO na segunda confirmação não grava nada (GET confirma a lista antiga).
5. A com um serviço PENDENTE → pop-up ao abrir a página; simulação/PUT direto pela API → 409.
5b. Corrida (teste manual com breakpoint ou duas sessões): segurar a transação do PUT no ponto da trava e aceitar a proposta pelo colecionador → o aceite espera; depois do commit, recebe "A solicitação mudou de estado". Na ordem inversa, o PUT recebe 409.
6. Meu Perfil do mecânico não mostra mais os serviços; PUT/PATCH de perfil continuam funcionando só com nome/telefone.
7. Cadastro de mecânico novo continua exigindo ao menos um serviço.

---

## 2. Login e senhas — mostrar/ocultar senha

> **Status:** implementado e commitado em 2026-11-29 (4e5875e). Só Frontend.

### Contexto
Só o cadastro (Etapa 1) tinha o botão de exibir/ocultar senha, e ele usava emojis (👁️ / 🙈). Os outros campos de senha não tinham o botão.

Campos de senha da aplicação (todos usam `CampoTexto`, em `components/FormField.tsx`):

| Tela | Arquivo |
|---|---|
| Login | `pages/Login/Login.tsx` |
| Cadastro, etapa 1 | `pages/Cadastro/Etapa1.tsx` |
| Perfil → Segurança (trocar senha logado) | `pages/Perfil/AbaSeguranca.tsx` |
| Redefinir senha (esqueci a senha) | `pages/RecuperarSenha/RedefinirSenha.tsx` |

### Decisões
- O botão fica no componente: **todo `CampoTexto` com `type="password"` ganha o olho**. A prop opcional `olhoSenha` foi removida, então campos de senha criados depois já vêm com ele.
- Emojis trocados por **ícones SVG inline** de traço fino (estilo Lucide/Feather), sem biblioteca nova. Senha oculta → olho ("Exibir senha"); senha visível → olho riscado ("Ocultar senha").
- Acessibilidade: `aria-label`/`title`, `aria-pressed`, SVG com `aria-hidden`, contorno de foco pelo teclado. O botão é `type="button"`, então não envia o formulário.
- Visual: cor `--cor-texto-suave`, hover e foco na `--cor-primaria`.

### Arquivos
- `Frontend/src/components/FormField.tsx`: `IconeOlho`, `IconeOlhoRiscado`; olho automático para `type="password"`.
- `Frontend/src/pages/Cadastro/Etapa1.tsx`: removida a prop `olhoSenha`.
- `Frontend/src/styles/global.css`: `.campo-senha-olho` (botão 32px centralizado, hover, `:focus-visible`).

### Verificação
1. `npm run build` no Frontend sem erros.
2. Nas 4 telas: o clique alterna texto/oculto e troca o ícone; o clique não envia o formulário e Enter no campo continua enviando; Tab chega no botão com contorno visível; o ícone fica alinhado também com o campo em erro.

---

## 3. Catálogo de carros (FIPE), seta de voltar global e ajustes de linguagem

> **Status:** implementado e commitado em 2026-12-05 (6e95cc3). Backend e Frontend. Suíte do backend verde (202 testes) e build do frontend sem erros.

### 3.1 Catálogo de carros (marca, modelo e cor em listas fechadas)

**Contexto:** marca, modelo e cor eram texto livre no carro e nos filtros de clube e evento. Isso gerava grafias diferentes para o mesmo carro ("VW", "Volks", "Volkswagen"), que quebravam a comparação dos filtros dos clubes e dos eventos.

**Decisões:**
- Listas fechadas montadas a partir da **Tabela FIPE** (dez/2026), mais os clássicos nacionais que estão fora dela (DKW-Vemag, Simca, Willys, Puma…).
- Cada lista tem uma saída para o que não está nela: **"Outra marca"** (`Marca.OUTRA`), **"Outro modelo"** (`Modelo.OUTRO`, que vale para qualquer marca) e **"Outra cor"** (`Cor.OUTRA`).
- O banco e o JSON guardam o **nome da constante** (`VOLKSWAGEN_GOL`). O rótulo ("Volkswagen Gol") é só o texto exibido.
- As colunas ficam **VARCHAR** (`columnDefinition`), e não `ENUM` do MySQL: um valor novo entra só com uma constante nova no código, sem alterar o banco.
- **Nunca renomear nem remover uma constante em uso**, porque o valor gravado no banco deixaria de ser lido.

**Backend:**
- Enums em `models/enums/carros/`:
  - `Marca`: 112 marcas mais `OUTRA`;
  - `Modelo`: 1.088 modelos mais `OUTRO`, cada um ligado à sua marca (`getMarca()`, `pertenceA(marca)`);
  - `Cor`: 17 cores mais `OUTRA`.
- `Carro.marca/modelo/cor` passam de `String` para `Marca`/`Modelo`/`Cor` (`@Enumerated(STRING)`, `@NotNull`). As colunas continuam `marca_Carro`, `modelo_Carro` e `cor_Carro`.
- `FiltroCarro.marcas/modelos/cores` passam de `Set<String>` para `Set<Marca>`/`Set<Modelo>`/`Set<Cor>`. As tabelas `FiltroCarro_Marcas`, `FiltroCarro_Modelos` e `FiltroCarro_Cores` continuam as mesmas.
- **Validação:**
  - valor fora da lista → **400** (Jackson);
  - no carro, modelo de outra marca → **422** em `CarroService.validarModeloDaMarca` ("O modelo X não é da marca Y…");
  - no filtro, com marcas marcadas, cada modelo tem de ser de uma delas ou `OUTRO` → **422** em `FiltroCarroMapper`.
- `CompatibilidadeFiltro`: marca, modelo e cor passaram a ser comparados como os demais enums (pertence ao conjunto). Acabou a comparação de texto com `trim` e sem diferenciar maiúsculas.
- **`config/MigracaoCatalogoCarro`** (`ApplicationRunner`, idempotente): na subida, converte os textos antigos dos carros e dos filtros para as constantes. Usa apelidos ("vw" → `VOLKSWAGEN`, "gm" → `CHEVROLET`…) e prefixos ("gol g5" → `VOLKSWAGEN_GOL`). O que não for reconhecido vira `OUTRA`/`OUTRO`. **Pode sair do código** quando todos os bancos em uso já tiverem subido com esta versão.

**Frontend:**
- `utils/catalogoCarro.ts`: espelho dos três enums (`LABEL_MARCA`, `MODELOS`, `LABEL_COR`) e as funções `rotuloMarca`, `rotuloModelo`, `rotuloCor`, `modelosDaMarca`, `modeloPertenceAMarca`, `descreverCarro` ("Volkswagen Gol") e `rotuloModeloComMarca`.
- **`CatalogoCarroEspelhoTest`** (backend) falha se o espelho divergir dos enums. Para acrescentar um valor, a constante entra nos dois lados.
- Cadastro e edição do carro (`CarroForm`): marca, modelo (filtrado pela marca escolhida) e cor em listas.
- Filtros de clube e evento (`FiltroCarroForm`):
  - marca e modelo usam o novo `components/SeletorMultiplo.tsx` (lista com busca e várias escolhas, no estilo da OLX), e o modelo mostra só os das marcas marcadas;
  - cor virou opções marcáveis, como os demais enums.
- Todas as telas exibem "Volkswagen Gol" e "Prata" (`descreverCarro`, `rotuloCor`) em vez do nome da constante.

### 3.2 Seta "Voltar" global

**Contexto:** cada tela tinha o seu botão "← Voltar ao …", com destino fixo. Em várias delas o destino não era a tela de onde o usuário tinha vindo.

**Decisões e peças:**
- **`components/BotaoVoltar.tsx`**: seta "Voltar" no topo de **todas** as telas, colocada uma única vez no `Layout`. Não aparece nas telas principais abertas direto, onde não há para onde voltar.
- **`utils/navegacao.ts`**: guarda no `sessionStorage` o histórico **desta aba**, pelo índice de cada entrada do histórico do React Router (`history.state.idx`). Por isso resiste ao F5. Com isso, a seta:
  - nunca sai do CarsHub;
  - pula telas repetidas;
  - não volta para telas de antes do logout;
  - sem histórico, vai para a tela "de cima" (`rotaPai`).
- **`hooks/useNavegacao.ts`**: `useRegistrarNavegacao` (registra cada tela, uma vez, no `Layout`), `useVoltar` e `useVoltarPara`. Salvar, cancelar e excluir voltam **sem deixar o formulário no histórico**.
- Os botões "← Voltar ao …" duplicados dos cabeçalhos foram removidos.

### 3.3 Evento sem login e ajustes de linguagem

- **Detalhe do evento sem login** (`CatalogoDetalhe`): ganhou "Faça login em sua conta para se inscrever: **Entrar**". Depois do login, o usuário volta ao mesmo evento (o `Login` lê o estado `de`, aceito só no formato `/eventos/{id}`).
- **Proposta sem localização:** a mensagem orienta a ir a "Perfil > Localização (botão "Salvar localização")", sem citar a requisição.
- **Avisos com a situação legível:** "Inscrição confirmada! Situação: Confirmada" (`LABEL_STATUS_INSCRICAO`), em vez do nome da constante.
- **Logs do backend no padrão brasileiro:** `logging.pattern.dateformat: "dd/MM/yyyy HH:mm:ss.SSS"` em `application.yaml`. A API continua trafegando datas em ISO.

### 3.4 Testes

- `CatalogoCarroTest`: todo modelo tem marca; `OUTRA` só aceita `OUTRO`; as constantes cabem nas colunas (30/30/20); rótulos não se repetem; "Outra/Outro" ficam por último. `CatalogoCarroEspelhoTest`: backend igual ao frontend.
- `MigracaoCatalogoCarroTest` (unitário: constante, rótulo sem acento, apelido, prefixo, forma feminina da cor e o que vira Outra/Outro) e `MigracaoCatalogoCarroIntegrationTest` (carros e filtros convertidos no banco; o que já é constante não muda).
- `CarroIntegrationTest`, `ClubeIntegrationTest`, `CompatibilidadeFiltroTest` e `CarregadorFiltroCarroIntegrationTest` foram atualizados para as constantes. O `CarroIntegrationTest` cobre o 422 de modelo de outra marca, o 400 de texto livre e o `OUTRO` valendo para qualquer marca. A mesma regra no filtro (`FiltroCarroMapper`) ainda não tem teste próprio.

### 3.5 Verificação

1. Cadastrar um carro: escolher a marca, ver a lista de modelos filtrada e escolher a cor na lista. Um modelo de outra marca enviado direto pela API → 422.
2. Clube com marca {Volkswagen} e modelo {Fusca}: o seletor de modelos mostra só os modelos da Volkswagen, e só o Fusca da garagem aparece como compatível.
3. Banco com carros antigos em texto: subir o backend → a garagem abre e os carros aparecem com a marca e o modelo convertidos (ou "Outra marca"/"Outro modelo").
4. Navegar Garagem → Carro → Editar → salvar: a seta volta para o carro, sem passar pelo formulário. Depois de sair da conta e entrar de novo, a seta não volta para telas da sessão anterior.
5. Deslogado, abrir um evento → "Entrar" → depois do login, volta ao mesmo evento.
