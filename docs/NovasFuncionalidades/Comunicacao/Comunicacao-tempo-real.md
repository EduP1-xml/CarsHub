# Comunicação em tempo real: atualizar a tela do outro usuário

> **Status:** discussão registrada em 04/12/2026. **Nada foi implementado.**
> Este documento é a base para planejar a funcionalidade no plan mode. As decisões em aberto estão na seção 9.
> **Inclinação atual:** SSE (Server-Sent Events). O polling fica registrado como alternativa.
> **Dependência:** a forma de autenticação vai mudar **antes**, numa sessão separada (seção 8.1).
> **Revisado em 10/12/2026** contra o código atual. A autenticação ainda não mudou (tokens no `localStorage`). Não há nada de SSE no código. O polling da conclusão continua o único ponto de atualização automática. Entraram duas observações: a troca de "Serviços ofertados" do mecânico também precisa publicar aviso (5.2), e o C2 do [plano de UI/UX](../../plano-acao-ui-ux-mobile.md) trata do mesmo problema (seção 9, decisão 8).

---

## 1. Problema

Um serviço (mecânico ou guincho) envolve duas pessoas: o colecionador e o prestador. Quando uma delas muda o estado do serviço, a tela da outra **não se atualiza**. A mudança só aparece quando o usuário recarrega a página.

Exemplos testados:
- o colecionador confirma a chegada e a tela do mecânico continua igual;
- o prestador envia a proposta e o "Meus serviços" do colecionador não mostra a proposta;
- o mecânico confirma a chegada e o colecionador não vê.

**O que já existe:** só na confirmação da conclusão. Quando um lado já confirmou, a tela consulta o serviço a cada 5 segundos, em silêncio, até virar "Serviço finalizado". Isso está em [SecaoConclusao.tsx](../../../Frontend/src/components/servicos/SecaoConclusao.tsx) com `atualizarEmSilencio`, nos detalhes do colecionador e do prestador. É um polling pontual.

**Objetivo:** toda mudança de estado feita por uma pessoa aparece na tela da outra em poucos segundos, sem recarregar a página e sem apagar o que ela estiver digitando.

---

## 2. Onde a atualização automática importa

Só vale atualizar automaticamente o dado que **outra pessoa** altera **enquanto você está olhando**. O que muda só pela ação do próprio usuário já é atualizado depois do clique em salvar.

| Muda por ação de outra pessoa (vale atualizar) | Muda só pelo próprio usuário (não precisa) |
|---|---|
| Detalhe do serviço, colecionador ([ServicoDetalhe.tsx](../../../Frontend/src/pages/Servicos/ServicoDetalhe.tsx)) | Garagem, carros, fotos |
| Detalhe do serviço, prestador ([ServicoDetalhePrestador.tsx](../../../Frontend/src/pages/Prestador/ServicoDetalhePrestador.tsx)) | Perfil, senha, localização |
| "Meus serviços" ([ServicosColecionador.tsx](../../../Frontend/src/pages/Servicos/ServicosColecionador.tsx)): chega proposta, prestador confirma | Formulários de carro, evento e clube |
| "Fila de trabalho" ([FilaTrabalho.tsx](../../../Frontend/src/pages/Prestador/FilaTrabalho.tsx)) | Histórico de manutenção |
| "Disponíveis" ([PainelDisponiveis.tsx](../../../Frontend/src/pages/Prestador/PainelDisponiveis.tsx)): chamado novo, ou outro prestador pegou | Novo serviço (formulário) |
| *Candidatos:* vagas do evento no catálogo, inscritos e dashboard do organizador, membros e carros do clube | |

Telas com formulário longo ficam **fora** da atualização automática, porque são justamente as que mudam só pelo próprio usuário.

---

## 3. Opções

### 3.1 Polling: o navegador pergunta de tempos em tempos

**Como funciona:** enquanto a tela está aberta, ela consulta a API a cada N segundos (por exemplo 5s) e troca os dados na tela se algo mudou. É o mesmo mecanismo que já existe na conclusão do serviço.

**Por que considerar:**
- **Simples:** não exige nada novo no backend nem no nginx. Reaproveita as consultas que já existem (`buscarMeuChamado`, `buscarChamadoPrestador`, listas paginadas).
- **Independe da autenticação:** cada consulta é uma requisição comum, com o mesmo token e a mesma renovação automática do `client.ts`. Funciona hoje e continua funcionando depois da troca de autenticação.
- **Robusto:** não há conexão aberta para cair nem para reconectar. Se uma consulta falhar, a próxima resolve.
- **Fácil de testar e depurar:** são requisições normais, visíveis na aba de rede.

**Custos e limites:**
- **Requisições contínuas, mesmo quando nada mudou.** A 5s, são 12 por minuto por tela aberta. Isso custa bateria e dados do celular e gera carga no banco.
- **Entra no limite de requisições:** 120 por minuto por IP (`RATE_LIMIT_REQUISICOES_POR_JANELA`). Várias abas no mesmo aparelho se somam.
- **Atraso de até N segundos.** Diminuir o intervalo aumenta o custo.
- **Não escala para muitas telas:** cada tela nova com polling multiplica o tráfego ocioso. Por isso só faz sentido nos pontos da seção 2.

### 3.2 SSE (Server-Sent Events): o servidor avisa quando algo muda (**preferida**)

**Como funciona:**
1. O navegador abre **uma** conexão HTTP longa com o backend (`text/event-stream`) e a mantém aberta.
2. Quando algo muda, o backend escreve um evento nessa conexão.
3. A tela que se interessa por aquele evento busca o dado atualizado.
4. Se a conexão cair, o navegador reconecta sozinho.

**Por que considerar:**
- **Tempo real de verdade:** a outra tela muda logo depois da ação, sem esperar o próximo ciclo.
- **Sem tráfego ocioso:** a conexão fica parada até haver algo a dizer. Não gasta o limite de requisições nem bateria com consultas inúteis.
- **Escala para mais telas sem custo extra:** acrescentar uma tela (por exemplo, os inscritos do organizador) é só fazer o backend publicar mais um tipo de evento e a tela escutá-lo.
- **Do tamanho certo para o problema:** o servidor só precisa **avisar**; as ações do usuário continuam indo pela API REST. Não é preciso uma conexão nos dois sentidos.
- **Padrão da web:** é HTTP comum, atravessa o proxy nginx (com ajuste) e tem suporte nativo no Spring (`SseEmitter`) e no navegador (`EventSource`).

**Custos e limites:**
- **Trabalho no backend:** cada ação que muda estado precisa **publicar** um evento (seção 5.2). É o principal esforço.
- **Autenticação:** o `EventSource` nativo **não envia cabeçalhos**, mas hoje o access token vai no cabeçalho `Authorization` (seção 8.1).
- **Conexões abertas:** cada usuário logado mantém uma conexão. No HTTP/1.1, o navegador limita **6 conexões por endereço**, e cada aba aberta consome uma. Com HTTPS vem o HTTP/2, que elimina esse limite (seção 8.2).
- **nginx:** precisa de `proxy_buffering off` e de um timeout longo nessa rota.
- **Mais de uma instância do backend** exigiria um broker (por exemplo, Redis pub/sub) para o aviso chegar à instância onde o usuário está conectado. Hoje há uma instância só.

### 3.3 WebSocket (descartado por ora)

É uma conexão nos dois sentidos, ideal para chat e jogos. Aqui o navegador não precisa mandar nada pela conexão, porque as ações já vão pela API. Seria mais complexo (protocolo próprio, STOMP, segurança à parte) sem ganho para este caso.

### 3.4 Comparação

| | Polling | SSE |
|---|---|---|
| Atraso até a outra tela mudar | Até N segundos | Imediato |
| Tráfego quando nada muda | Constante (12 req/min por tela a 5s) | Nenhum |
| Mudanças no backend | Nenhuma | Publicar eventos + rota de inscrição |
| Mudanças no nginx | Nenhuma | `proxy_buffering off`, timeout longo |
| Depende da autenticação | Não | Sim (cabeçalhos no `EventSource`) |
| Estender a mais telas | Aumenta o custo | Barato |
| Combina com HTTPS/HTTP2 | Indiferente | Sim, remove o limite de 6 conexões |

---

## 4. Princípio comum: avisar, não enviar o dado

Vale para as duas opções, mas é essencial no SSE. O evento leva **só o aviso** do que mudou, por exemplo:

```json
{ "tipo": "servico", "id": "3f6c…", "status": "CHEGOU" }
```

Ao receber, a tela **busca o dado pela API de sempre**. Vantagens:
- **Segurança:** a permissão de quem pode ver o quê continua sendo checada nas rotas já existentes. O aviso não vaza dados de outra pessoa.
- **Sem duplicar formato:** as telas continuam usando os mesmos DTOs.
- **Tolerância a falhas:** se um aviso se perder (reconexão, aba dormindo), a próxima busca traz o estado correto.

**Tipos de dado suportados:** o SSE transporta texto UTF-8, normalmente JSON, então qualquer dado que vire texto passa. Arquivos binários (fotos) não trafegam por ele e nem precisam, porque a foto já é uma URL que a tela carrega normalmente.

---

## 5. Desenho com SSE (para o plano)

### 5.1 Conexão
- **Uma conexão por usuário logado**, não por tela. Ela é aberta ao entrar no sistema (por exemplo, no `AuthContext`) e fechada no logout.
- **Rota de inscrição** no backend, por exemplo `GET /api/carshub/eventos-tempo-real`, que devolve um `SseEmitter` registrado por usuário. É autenticada e cada usuário recebe só os próprios avisos.
- **Batimento periódico** (comentário vazio a cada ~25s), para o nginx e os roteadores não derrubarem a conexão ociosa.
- **Reconexão automática** do navegador. Depois de reconectar, as telas abertas fazem uma busca para não perder nada.

### 5.2 Publicação no backend
- Os pontos que mudam o estado do serviço publicam um aviso para as **duas partes** (colecionador e prestador): proposta enviada, aceita ou rejeitada, foto inicial, confirmação de chegada (cada lado), fotos finais, avaliação, confirmação de conclusão, cancelamento e expiração pelas tasks (`PropostaExpiradaTask` e similares).
- "Disponíveis": um chamado novo, ou um chamado que saiu da rede, avisa os prestadores daquele tipo. É preciso decidir se avisa todos ou só os da região/raio (seção 9).
- **Troca dos serviços ofertados do mecânico** (`PUT /mecanicos/servicos-ofertados`, item 1 do [plano de ajustes](../../Implementado/plano-acao-ajustes.md)). O `recalcularRedeDoMecanico` muda a rede de chamados abertos e devolve à rede as propostas do mecânico nos chamados que ele deixou de cobrir, e cada uma dessas mudanças precisa de aviso:
  - o **colecionador** desses chamados precisa saber que a proposta sumiu e o chamado voltou a "aguardando propostas";
  - os **chamados ganhos e perdidos** mudam o "Disponíveis" do próprio mecânico.

  Publicar depois do commit, como as demais.
- **Publicar só depois do commit** da transação (`TransactionSynchronization` ou `@TransactionalEventListener(phase = AFTER_COMMIT)`). Assim ninguém é avisado de algo que foi desfeito por rollback, e a busca que vem em seguida já enxerga o dado novo.
- Um componente central (por exemplo `NotificadorTempoReal`) guarda as conexões por usuário e envia. Conexões mortas são removidas ao falhar o envio.

### 5.3 No front
- Um hook do tipo `useAvisoTempoReal(tipo, id, aoReceber)`: cada tela escuta só o que lhe interessa. O detalhe do serviço escuta o próprio serviço; a fila escuta os serviços do prestador; "Disponíveis" escuta os chamados da rede.
- `aoReceber` chama a busca silenciosa que já existe (`atualizarEmSilencio`) ou o equivalente nas listas.
- O polling da conclusão ([SecaoConclusao.tsx](../../../Frontend/src/components/servicos/SecaoConclusao.tsx)) pode virar um **plano B**: só roda se a conexão SSE estiver caída.

### 5.4 nginx ([Frontend/nginx.conf](../../../Frontend/nginx.conf))
Uma `location` própria para a rota de eventos, com:
- `proxy_buffering off`, para os eventos saírem na hora;
- `proxy_read_timeout` longo (por exemplo, 1h);
- `proxy_http_version 1.1` e `Connection ""`.

Os mesmos cabeçalhos repassados que a `/api/` já envia.

### 5.5 Testes
- Integração: abrir a inscrição com MockMvc assíncrono, executar uma ação (aceitar proposta) e conferir que o aviso chegou às duas partes, e **não** a um terceiro.
- O aviso não sai quando a transação faz rollback.
- Manual: colecionador no celular e mecânico no PC. Cada ação de um aparece no outro sem recarregar.

---

## 6. Desenho com polling (alternativa)

- **Generalizar o que existe:** um hook do tipo `useAtualizacaoPeriodica(buscar, ativo, intervaloMs)`, usado nas telas da seção 2.
- **Só enquanto faz sentido:** no detalhe do serviço, enquanto o status não for FINALIZADO ou cancelado. Nas listas, enquanto a tela estiver aberta.
- **Pausar com a aba em segundo plano** (`document.visibilityState`) e buscar uma vez ao voltar.
- **Intervalo:** 5s no detalhe do serviço e 10–15s nas listas, para caber com folga no limite de 120 requisições por minuto.
- **Não acumular chamadas:** só agendar a próxima depois que a anterior terminar.
- **Em "Disponíveis", trocar a tela de carregamento por uma busca silenciosa** (seção 7).

---

## 7. Não apagar o que o usuário está digitando

Vale igual para polling e SSE: muda só o gatilho, a forma de atualizar é a mesma.

**Regras gerais:**
1. **Separar o dado do servidor do rascunho do usuário.** A atualização troca só o objeto vindo da API. O que a pessoa digita fica em estado próprio do componente, que a atualização não toca.
2. **Atualizar em silêncio.** Nunca mostrar a tela de carregamento numa atualização automática, porque ela desmonta os componentes e perde o que estava digitado. É o que o `atualizarEmSilencio` já faz.
3. **Manter a estrutura estável.** Uma seção que a pessoa está usando não pode sumir e reaparecer por causa da atualização.
4. **Se o que está sendo editado deixar de existir ou de ser permitido, avisar** em vez de sumir com a tela.

| Tela | O que pode estar em andamento | Como fica protegido |
|---|---|---|
| Detalhe do serviço (os dois lados) | Avaliação: nota e comentário | Já é estado próprio de [SecaoAvaliacao.tsx](../../../Frontend/src/components/servicos/SecaoAvaliacao.tsx). Sobrevive desde que a seção não seja desmontada. |
| Detalhe do serviço | Foto em pré-visualização, ainda não confirmada | Estado próprio do `EnvioFotoEvidencia`; continua lá. |
| Detalhe do serviço (colecionador) | Janela "Cancelar solicitação?" aberta | Se o status mudar para um em que cancelar não é permitido, a janela fecha com um aviso claro em vez de falhar no clique. |
| "Disponíveis" (prestador) | Valor e localização da proposta, numa janela | Hoje a tela usa a tela de carregamento; **precisa de busca silenciosa**. A janela usa a cópia do chamado escolhido. Se outro prestador pegar o chamado, a janela fica aberta com a frase "Este chamado acabou de ser aceito por outro prestador" e o botão de enviar desativado. |
| "Disponíveis" | Filtros: raio, endereço, GPS | Estado da página. A atualização reaproveita os mesmos filtros. |
| "Meus serviços" e "Fila de trabalho" | Página atual, rolagem, botão em processamento | Mantém a página e a rolagem. Não atualiza enquanto "Aceitar/Rejeitar proposta" estiver em andamento. |
| Listas em geral | Item que some ou muda de posição | Destacar a mudança em vez de reorganizar a lista sob o clique do usuário. |

---

## 8. Dependências

### 8.1 Autenticação (será alterada antes, em sessão separada)
Hoje o access token e o refresh token ficam no `localStorage` ([utils/sessao.ts](../../../Frontend/src/utils/sessao.ts)). O access token, que vale 15 minutos, vai no cabeçalho `Authorization` ([client.ts](../../../Frontend/src/api/client.ts)). O CSRF é por cookie (`XSRF-TOKEN`).

Para o SSE, o problema é que o `EventSource` nativo **não envia cabeçalhos**. Há três saídas:
1. **Autenticação por cookie HttpOnly.** É a mais natural se a mudança de autenticação for nessa direção, porque o navegador envia o cookie sozinho na conexão de eventos.
2. **`fetch` com leitura em fluxo** (ou a biblioteca `@microsoft/fetch-event-source`), que aceita cabeçalhos. A reconexão precisa ser feita à mão.
3. **Ingresso de uso único:** uma rota autenticada devolve um código curto, que vai na URL da conexão de eventos.

Em qualquer caso, a conexão precisa ser **renovada quando o token expira** e **fechada no logout**.

**Definir a nova autenticação antes de planejar o SSE**, porque ela decide entre as três saídas.

### 8.2 HTTPS e HTTP/2
Ver [docs/NovasFuncionalidades/HTTPS/HTTPS.md](../HTTPS/HTTPS.md).
- Com HTTPS, o nginx pode servir **HTTP/2**, que acaba com o limite de 6 conexões por endereço. Sem isso, cada aba aberta prende uma conexão de eventos.
- A `location` de eventos do nginx pode entrar junto com a configuração de TLS.

---

## 9. Decisões em aberto (para o plan mode)

1. **SSE ou polling.** Preferência atual: SSE. Considerar polling como plano B quando a conexão cair?
2. **Autenticação da conexão de eventos:** cookie, `fetch` com cabeçalho ou ingresso de uso único. Depende da nova autenticação.
3. **Alcance da primeira versão:** só serviços (detalhe e listas), ou também os candidatos da seção 2 (vagas de evento, inscritos do organizador, clube)?
4. **"Disponíveis":** avisar todos os prestadores do tipo ou só os da região/raio de cada um?
5. **Fazer junto com o HTTPS ou depois** (HTTP/2, `location` do nginx)?
6. **Expiração por tasks** (proposta e solicitação expiradas): também publicam aviso?
7. **Intervalos**, se houver polling: 5s no detalhe e 10–15s nas listas?
8. **Relação com o plano de UI/UX** ([plano-acao-ui-ux-mobile.md](../../plano-acao-ui-ux-mobile.md), C2), que propõe o mesmo hook `useAtualizacaoPeriodica` com polling de 15s no detalhe do serviço. Os dois documentos não podem ser implementados cada um por conta própria. Decidir qual é o dono do problema:
   - o SSE aqui, com o C2 como plano B;
   - ou o C2 primeiro, sendo trocado pelo SSE depois.

   Em qualquer caso, um **único** hook de polling.
