# Preenchimento de endereço por CEP — discussão e base para o plano

> **Status:** discussão registrada em 02/12/2026. **Nada foi implementado.**
> Este documento é o ponto de partida para planejar a funcionalidade em modo de planejamento (plan mode). As decisões em aberto estão na seção 8.
> **Revisado em 10/12/2026** contra o código atual. O plano de fotos foi concluído (a decisão 3 deixou de existir). O formulário de evento e o novo serviço continuam com o endereço como descrito aqui. Nenhuma implementação posterior impede o plano.

---

## 1. Objetivo

Quando o usuário digitar o CEP, a aplicação preenche sozinha **rua, bairro, cidade e UF**. O usuário só completa **número** e **complemento**.

Ganhos esperados:
- menos digitação e menos erro de digitação;
- endereço padronizado (nomes de rua e bairro como estão na base de CEPs);
- menos falhas ao localizar o endereço no mapa na hora de salvar, o que também **economiza a cota do Google Geocoding** (limite do projeto: 999 consultas por mês).

---

## 2. Onde a aplicação usa endereço hoje

| Tela | Como o endereço entra | Encaixe do CEP |
|---|---|---|
| **Formulário de evento** ([EventoForm.tsx](../../../Frontend/src/pages/Organizador/EventoForm.tsx)) | Campos separados: rua, número, complemento, bairro, cidade, UF e CEP. Ao salvar, o backend localiza o endereço no mapa (Google Geocoding, bloqueante). | **Direto.** É o caso principal. |
| **Novo serviço** ([NovoServico.tsx](../../../Frontend/src/pages/Servicos/NovoServico.tsx)) | Prioridade: GPS (latitude + longitude) → **endereço digitado em texto livre** ("Ou endereço da ocorrência") → localização do perfil. | **Opcional.** Trocar o texto livre por CEP + número + complemento, montando o endereço. Fica mais confiável, mas muda o fluxo de uma tela já validada. Se entrar, precisa manter o pop-up "mesmo endereço?" (`ModalMesmaLocalizacao`), que hoje aparece antes de enviar um endereço digitado quando o perfil já tem localização (economia de cota). |
| **Perfil > Localização** ([AbaLocalizacao.tsx](../../../Frontend/src/pages/Perfil/AbaLocalizacao.tsx)) | Latitude e longitude, com geocodificação reversa (coordenada → endereço) pelo Google. Ninguém digita CEP. | **Não se aplica.** |

No backend, o CEP aparece em `Evento`, em `Entusiasta` (endereço embutido, `cepEndereco_Entusiasta`) e em `EnderecoOcorrencia` (serviços).

---

## 3. Como o preenchimento por CEP funciona

1. O usuário digita o CEP; o campo aplica a máscara `00000-000`.
2. **Ao completar os 8 dígitos** (sem precisar sair do campo), a aplicação consulta a base de CEPs.
3. A resposta traz rua, bairro, cidade e UF, e a aplicação preenche esses campos.
4. O foco vai para **Número**. Número e complemento nenhuma base de CEP conhece.
5. O usuário pode corrigir qualquer campo preenchido. O preenchimento só ajuda, **nunca trava** o formulário.

### Casos que precisam de tratamento

| Caso | Comportamento esperado |
|---|---|
| **CEP de cidade pequena (CEP único da cidade)** | Volta só cidade e UF. Rua e bairro ficam em branco para o usuário digitar. |
| **CEP inexistente** | Erro no próprio campo: "CEP não encontrado." O usuário preenche à mão. |
| **Serviço de CEP fora do ar ou lento** | Aviso: "Não foi possível buscar o CEP agora; preencha o endereço manualmente." O cadastro **nunca** depende da consulta. |
| **CEP trocado depois de já preenchido** | Sobrescreve rua, bairro, cidade e UF; **mantém** número e complemento. |
| **Digitação rápida ou CEP alterado durante a consulta** | Só vale a resposta da última consulta; as anteriores são descartadas. |
| **Indicação de carregamento** | Indicador discreto no campo enquanto a consulta acontece. |

---

## 4. Fontes de dados

| Fonte | Observações |
|---|---|
| **ViaCEP** (`https://viacep.com.br/ws/{cep}/json/`) | A mais usada, gratuita, sem chave e estável. Devolve `logradouro`, `bairro`, `localidade`, `uf` e `complemento`; quando o CEP não existe, devolve `"erro": true`. **Não traz coordenadas.** |
| **BrasilAPI** (`https://brasilapi.com.br/api/cep/v1/{cep}` e `/v2/`) | Gratuita, consulta várias bases (Correios, ViaCEP e outras). A **v2** às vezes traz coordenadas, mas **sem garantia** (muitos CEPs vêm sem coordenadas ou com um ponto aproximado). Boa como **reserva** do ViaCEP. |
| Correios (oficial) | Exige contrato. Não vale para o projeto. |

**Conclusão:** o CEP **não substitui** a localização no mapa. Ao salvar, o Google Geocoding continua sendo chamado; o CEP só deixa o endereço padronizado antes disso.

---

## 5. Opções de implementação

### Opção A — o navegador consulta o ViaCEP direto

- **Prós:** é a mais rápida de fazer, só no frontend, sem endpoint novo.
- **Contras:**
  - o navegador do usuário passa a falar com um serviço de terceiros (o IP do usuário vai para o ViaCEP);
  - sem cache e sem reserva se o ViaCEP cair;
  - complica uma política de segurança de conteúdo (CSP) mais rígida quando o HTTPS chegar, porque será preciso liberar outro domínio em `connect-src`.

### Opção B — endpoint próprio no backend (**recomendada**)

`GET /api/carshub/enderecos/cep/{cep}`: o backend consulta o ViaCEP, com o BrasilAPI de reserva.

- **Prós:**
  - segue o **padrão que o projeto já usa na geocodificação** ([GeocodificacaoService](../../../src/main/java/carshub/com/br/backend/services/geocodificacao)): tempo limite, novas tentativas e bloqueio temporário (circuit breaker) quando o serviço externo falha;
  - **cache** das respostas, porque CEP quase não muda: um evento editado várias vezes não refaz a consulta;
  - o frontend continua falando **só com a nossa API**, já coberta pelo `RateLimitFilter` e pela validação;
  - nos testes, o cliente HTTP é substituído por um simulado, como já fazemos com o Google (`@MockitoBean`);
  - configuração no padrão do projeto (`application.yaml` + `.env`, sem valores fixos).
- **Contras:** um pouco mais de código (endpoint, cliente HTTP, cache e testes).

#### Esboço da opção B (para detalhar no plano)

- **Resposta:** `{ cep, rua, bairro, cidade, uf }`, com campos vazios quando a base não tiver o dado (CEP único da cidade).
- **Erros:**
  - CEP com formato inválido → 400;
  - CEP inexistente → 404 "CEP não encontrado.";
  - serviços fora do ar → 503 ou 504, com mensagem amigável.
- **Componentes prováveis:**
  - `ConsultaCepService`: ViaCEP → BrasilAPI → erro;
  - cliente HTTP com tempo limite (como o `ClientesGeocodificacao`);
  - cache em memória com prazo de validade;
  - `EnderecoController` (ou rota em um controller existente).
- **Configuração** (`application.yaml` + `.env`): URL das fontes, tempos limite, novas tentativas, prazo do cache e liga/desliga.
- **Segurança:** a rota pode ser pública ou autenticada (a decidir). Fica sob o limite de requisições do `RateLimitFilter`.

---

## 6. Frontend (vale para as duas opções)

- Um componente ou hook reutilizável (por exemplo `useBuscaCep` ou `CampoCep`) com máscara, consulta ao completar 8 dígitos, indicador de carregamento, descarte de respostas antigas e mensagens de erro.
- **EventoForm:** o CEP passa a ser o **primeiro** campo da seção de endereço.
- Preenchimento: sobrescreve rua, bairro, cidade e UF; mantém número e complemento; move o foco para Número.
- Mensagens em linguagem de usuário (regra do projeto: nada de termos técnicos ou códigos HTTP na tela).

---

## 7. Relação com o que já existe

- **Geocodificação ao salvar o evento:** continua igual. O endereço preenchido pelo CEP só aumenta a chance de acerto.
- **Cota do Google (999/mês):** menos falhas de geocodificação significam menos tentativas desperdiçadas.
- **Rodar no celular / HTTPS:** com a opção B, nada muda além do que já está pendente sobre rodar no celular. Com a opção A, o domínio do ViaCEP entraria na CSP.

---

## 8. Decisões em aberto (responder no plan mode)

1. **Implementação:** opção A (navegador consulta o ViaCEP direto) ou **opção B (endpoint próprio no backend — recomendada)**?
2. **Escopo:** só o formulário de evento, ou também o endereço do novo serviço (trocando o texto livre por CEP + número + complemento)?
3. **Rota pública ou autenticada** (só na opção B)? Se for autenticada, levar em conta que a forma de autenticação vai mudar antes da comunicação em tempo real ([Comunicacao-tempo-real.md](../Comunicacao/Comunicacao-tempo-real.md), seção 8.1).
4. **Reserva:** usar o BrasilAPI como reserva do ViaCEP, ou só o ViaCEP?

*(A antiga decisão "fazer antes ou depois das etapas de fotos" saiu: o plano de fotos foi concluído em 05/12/2026.)*

---

## 9. Checklist de aceite (rascunho)

- [ ] Digitar um CEP válido preenche rua, bairro, cidade e UF e leva o foco para Número.
- [ ] CEP único da cidade preenche só cidade e UF.
- [ ] CEP inexistente mostra "CEP não encontrado." e permite preencher à mão.
- [ ] Com o serviço de CEP fora do ar, aparece o aviso e o formulário continua utilizável.
- [ ] Trocar o CEP sobrescreve rua, bairro, cidade e UF, mas mantém número e complemento.
- [ ] Nenhum texto técnico na tela.
- [ ] (Opção B) Tempo limite, reserva, cache e limite de requisições funcionando, com testes de integração simulando as fontes externas.
