# Contexto da funcionalidade de Fotos (para continuar em outra sessão)

> **Objetivo deste arquivo:** permitir retomar o trabalho de fotos numa sessão nova sem reler o histórico.
> **Plano oficial:** [docs/NovasFuncionalidades/Fotos/plano-acao-fotos.md](plano-acao-fotos.md) (os documentos foram movidos de `docs/` e `docs/CEP/` para `docs/NovasFuncionalidades/`). A seção 1.1 de lá tem as decisões do usuário e prevalece sobre o resto do plano.
> **Situação em 02/12/2026:** etapas 0 a 3 implementadas, validadas pelo usuário, commitadas e enviadas na branch `EduardosCode`. **Próxima: etapa 4.**

---

## 1. Origem e objetivo

Feedback da banca: limite de **5 fotos**, **arrastar e soltar** no computador, **câmera ou galeria em lote** no celular (de 1 até o limite) e **capa e reordenação**.

Decisões do usuário (já aplicadas; ver a seção 1.1 do plano):

| Tema | Decisão |
|---|---|
| Entidades | Carro, Evento e Clube seguem o mesmo padrão. |
| Foto de perfil | Continua com **1 foto** para todos os tipos de usuário. Ganha câmera (selfie) e compressão; ao trocar, a anterior é apagada do storage (já implementado). |
| Edição | Dados e fotos são **independentes**. O PUT e o PATCH de dados são JSON e não mexem em fotos. O botão **"Editar fotos"** abre o editor num modal, que salva pelo endpoint próprio `PUT …/{id}/fotos`. Dá para trocar só uma posição ou várias. |
| Botões de salvar | Um único **"Salvar alterações"** (envia só o que mudou; avisa "Nenhuma alteração para salvar."). O PUT continua existindo no backend. |
| Linguagem de API | **Nunca** aparece para o usuário (PATCH, PUT, slot, foto1, backend, códigos HTTP, `@Future`, "geocodificação bloqueante", "máx N", "≥", "1..16"). Vale para **todo o projeto** (etapa 6). |
| Exibição | Capa na projeção da garagem (`fotoCapa`). **Carrossel** em toda galeria com mais de 1 foto. As evidências do serviço (foto inicial e finais) ficam em **seções separadas** (decisão do usuário: sem carrossel). |
| URLs nulas | **Removido em 04/12/2026** (decisão do usuário): com o banco recriado do zero e o código atual, que não gera foto nula nem sem ordem, a migração da ordem, a task de nulos e o normalizador foram apagados, junto com a migração de URLs antigas. |
| Tipos | jpeg, jpg e png (o backend valida pela extensão). |
| Órfãos | Exclusão imediata depois do commit (feita) + **varredura** de órfãos com mais de 24h (etapa 5: `ArquivosOrfaosTask`, horário em `LIMPEZA_ORFAOS_CRON`, padrão 04:00). |
| Execução | Sem atalhos, em etapas; cada uma é validada pelo usuário antes do commit. |

---

## 2. Processo de trabalho combinado (obrigatório)

1. **Não editar código sem o usuário dizer "pode implementar"** (ou equivalente). Aprovar o plano não autoriza.
2. Ao fim de cada etapa: testes → rebuild do Docker → **o usuário valida** → só então commit e push.
3. Quando o commit e o push são aprovados: `docker compose up -d --build --wait <serviços afetados>` (`Frontend/**` → `frontend`; `src/**` → `backend`), conferir no log o "Started BackendApplication", **depois** commitar e fazer o push. Se o build falhar, não commitar.
4. Mensagem de commit **completa**: título + corpo por área (Backend, Frontend, Testes, Docs), terminando com `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
5. **Não commitar** as imagens de teste em `uploads/`. Adicionar os arquivos ao commit explicitamente. (O frontend no Docker — `Frontend/Dockerfile`, `Frontend/nginx.conf`, `Frontend/.dockerignore`, o serviço `frontend` do `docker-compose.yaml` — e o `iniciar.ps1` foram commitados a pedido do usuário em 02/12/2026.)
6. **Não mexer em nada de "rodar pelo celular"** (o `API_BASE` fixo em `http://localhost:8080` no `client.ts`, proxy do nginx etc.). Ver a seção 7.
7. Respostas ao usuário em pt-BR. Na tela, só linguagem de usuário.

---

## 3. Ambiente

- **Backend:** Spring Boot **4.1.1** (Spring 7, Hibernate 7, Jackson 3 nos conversores HTTP), Java 21.
  - JDK: `export JAVA_HOME="/c/Users/Eduardo Perdersoli/.jdks/azul-21.0.12.1"` (o `JAVA_HOME` do sistema não está definido).
  - Compilar: `./mvnw -q compile`. Testes: `./mvnw -q test` ou `-Dtest='Classe1,Classe2'`. Se aparecer o erro de CGLIB "Unable to load cache item", rodar com `clean`.
  - Os testes usam o **MySQL real** em `localhost:3307` (container `carshub-db`, root/root), com profile `test`. Os dados ficam no banco.
  - Resultado: `grep -h "Tests run:" target/surefire-reports/*.txt | awk -F'[:,]' '{r+=$2; f+=$4; e+=$6} END {print r,f,e}'`.
- **Docker Desktop:** às vezes está fechado. Abrir com `Start-Process "C:\Users\Eduardo Perdersoli\AppData\Local\Programs\DockerDesktop\Docker Desktop.exe"`.
  - Containers: `carshub-db`, `carshub-backend` (TZ America/Sao_Paulo), `carshub-frontend` (nginx na porta 5173) e `carshub-rustfs` (S3: API na 9000, console na 9001; credenciais = `STORAGE_S3_CHAVE_*` do `.env`).
- **Frontend:** React 18 + TypeScript + Vite + axios, CSS global (`Frontend/src/styles/global.css`, classes em português). Build: `cd Frontend && npm run build`.
- **Configuração:** o `application.yaml` **não tem valor padrão** (tudo vem do `.env`). As variáveis de fotos já estão no `.env` local e no `.env.example`: `FOTOS_MAXIMO=5`, `UPLOAD_MAX_FOTO=20MB`, `UPLOAD_MAX_TOTAL_FOTOS=100MB`, `LIMITE_DADOS_REQUISICAO=1MB` e `UPLOAD_MAX_REQUISICAO=101MB`. O profile de teste (`src/test/resources/application-test.yaml`) usa a soma das fotos em **2MB** e os dados em **64KB**.
- **Edição de arquivos grandes:** funcionou melhor com scripts Python no scratchpad (`s.replace` com `assert count == 1`). Heredoc com Python inline às vezes quebra no Git Bash.

---

## 4. O que já foi feito (etapas 0 a 3)

| Etapa | Commit | Conteúdo |
|---|---|---|
| 0 | e9b9867 (junto com a 1) | `plano-acao-fotos.md` atualizado com as decisões (seção 1.1), novos itens B7/B8/F6 e a seção 10 (HTTPS e alternativas para testar no celular). |
| 1 | **e9b9867** | Base: limite centralizado, ordem persistida, task de nulos, tamanhos, exclusão de arquivos, erros da foto de perfil, compressão no navegador. |
| 2 | **efb8a1e** | Carro: endpoint de fotos, `EditorFotos`, CarroForm com modal, capa na garagem, sanitização, testes de órfãos e datas relativas nos testes de evento. |
| 3 | **a44e6ab** | Evento e Clube no mesmo modelo, carrossel no detalhe do evento, datas do evento comparando data e hora. |

Suíte ao fim da etapa 3: **178 testes, 0 falhas.**

### 4.1 Backend: peças principais

- **`services/file/ValidadorFotos`** (lugar único das regras):
  - `maximo` vem de `app.fotos.maximo`;
  - `validarQuantidade(total)` lança 422 ("É permitido enviar no máximo N fotos.");
  - `validarTamanhoDasFotos` lança 413 (por foto e pela soma);
  - `validarTamanhoDosDados` lança 413 com a mensagem genérica `MENSAGEM_DADOS_EXCEDIDOS`;
  - `contarArquivos` e `descrever(DataSize)`.
- **`config/LimiteTamanhoMultipartInterceptor`** (registrado no `WebConfig`): roda em **todo** multipart e mede cada foto, a soma das fotos (todas as partes menos `dados`) e a parte `dados`.
- **`config/LimiteCorpoRequisicaoFilter`:** corpo não multipart acima de 1MB responde 413. Roda depois da cadeia de segurança, para a resposta levar os cabeçalhos de CORS.
- **`exceptions/TamanhoExcedidoException`** responde 413. No `GlobalException`, o `MaxUploadSizeExceededException` diferencia limite por arquivo e limite da requisição. Usa `HttpStatus.CONTENT_TOO_LARGE` (`PAYLOAD_TOO_LARGE` está obsoleto).
- **Ordem:** `@OrderColumn` nas três listas: `Carro.fotosCarro` → `ordemFoto_Carro` (tabela `FotosCarro_Carro`), `Evento.urlFotoEvento` → `ordemFoto_Evento` (`UrlFoto_Evento`), `Clube.fotosClube` → `ordemFoto_Clube` (`FotosClube_Clube`). **A capa é a posição 0.** O Hibernate criou as colunas como `int NOT NULL`, e as linhas antigas receberam 0.
- ~~`NormalizadorOrdemFotos`, `MigracaoOrdemFotos`, `FotosNulasTask` e `MigracaoUrlFotos`~~: **Removido em 04/12/2026** (decisão do usuário): com o banco recriado do zero e o código atual, que não gera foto nula nem sem ordem, a migração da ordem, a task de nulos e o normalizador foram apagados, junto com a migração de URLs antigas.
- **`FileStorageService`:**
  - `excluirPorUrl(url)` apaga no S3 (`deleteObject`) ou no disco. Só age em URL do próprio storage, **no formato relativo** (S3: `/carshub-uploads/uploads/...`, ou a base de `STORAGE_S3_URL_BASE`; disco: `/uploads/...`). URL com host ou porta não é aceita. Nunca lança exceção.
  - `excluirDepoisDoCommit(urls)` (`afterCommit`) e `excluirSeTransacaoFalhar(urls)` (rollback).
  - `salvarFotoPerfil` agora é `@Transactional`, lança 404 com `RecursoNaoEncontradoException` e apaga a foto anterior depois do commit.
  - Os 4 endpoints `/foto-perfil` (Entusiasta, Guincho, Mecânico, Organizador) perderam o try/catch; os erros vão para o `GlobalException`.
- **Exclusão de entidade:** `removerCarro`, `excluirEvento` e `excluirClube` chamam `excluirDepoisDoCommit` com as fotos.
- **`services/file/MontadorListaFotos.montar(atuais, pedidas, arquivos, nomeEntidade, pastaDono, idDono)`:**
  - valida tudo **antes** de gravar: URL que não pertence à entidade, item vazio ou repetido, `novo:N` fora do intervalo ou repetido (inclusive `novo:00`), arquivo sem posição na lista, total acima do limite. Erros respondem 422;
  - depois grava os arquivos novos (com `excluirSeTransacaoFalhar`), monta a lista final e agenda a exclusão das fotos que saíram (`excluirDepoisDoCommit`);
  - o chamador faz `lista.clear(); lista.addAll(finais)`.
- **DTO `models/dtos/fotos/ListaFotosDTO(@NotNull List<String> fotos)`.**
- **Endpoints de fotos** (multipart: parte `dados` = `{"fotos":[...]}` + partes `arquivos`):
  - `PUT /api/carshub/colecionador/carros/{id}/fotos` (dono; pasta `colecionador`);
  - `PUT /api/carshub/organizadores/eventos/{id}/fotos` (dono; pasta `organizador`);
  - `PUT /api/carshub/clubes/{id}/fotos` (só o administrador; pasta `entusiasta`).
- **Dados em JSON:** carro PUT e PATCH, evento PUT e PATCH, clube PUT. O POST de criação continua multipart (`dados` + `arquivos`, na ordem; a primeira é a capa).
- **Campos removidos dos DTOs de entrada:** `urlFotoCarro`, `urlFotoEvento` e `fotosClube`. Saíram também `foto1`, `foto2`, `aplicarFotoNoSlot` e os `substituirFotosSeHouverArquivos`.
- **Capa:**
  - `CarroGaragemProjecaoDTO.fotoCapa`, por subconsulta JPQL `(SELECT f FROM Carro capa JOIN capa.fotosCarro f WHERE capa = c AND INDEX(f) = 0)` nas duas queries do `CarroRepository`;
  - `CarroRespostaDTO.fotoCapa`;
  - `CarroRepository.buscarCapasDosCarros` (`INDEX(f) = 0`), usado pelo `ClubeService.fotoCapaDosCarros`;
  - `buscarFotosDosCarros` e `EventoRepository.buscarFotosDosEventos` ordenam por `INDEX(f)`.
- **Sanitizador:** `SanitizadorJsonDeserializer` passou a isentar os campos `fotos*` (as URLs precisam chegar intactas para a comparação).
- **Datas do evento:** as mensagens do `@Future` agora são "A data e a hora de início/término devem ser posteriores ao momento atual." O backend já comparava data e hora.

### 4.2 Frontend: peças principais

- **`utils/fotos.ts`:**
  - constantes `MAX_FOTOS=5`, `MAX_BYTES_POR_FOTO=20MB` e `MAX_BYTES_TOTAL_FOTOS=100MB`;
  - textos e `accept`: `ACEITAR_IMAGENS`, `AJUDA_FOTOS` e `AJUDA_FOTO_UNICA`;
  - funções `validarImagemLocal` (reexportada por `api/client.ts`), `prepararFoto(arquivo)` (valida o original → comprime → valida o comprimido) e `validarTotalDasFotos`.
- **`utils/comprimirImagem.ts`:** no máximo 1920px, JPEG 0,85, orientação EXIF aplicada, fundo branco e nome `.jpg`. Mantém a original se a comprimida ficar maior.
- **`components/EditorFotos.tsx`:**
  - itens `{chave, tipo:'existente', url} | {chave, tipo:'novo', arquivo}`; helpers `itensDeUrls` e `montarEnvioFotos(itens) → {fotos, arquivos}`;
  - área de soltar (com `pointer: fine`), Ctrl+V, "Escolher da galeria" e "Tirar foto" (`capture="environment"`, só com `pointer: coarse`);
  - lote acima do limite entra até as vagas, com aviso;
  - em cada miniatura: arrastar para reordenar, ◀ ▶, "★ Definir como capa", "Trocar" e ×; selos "Capa" e "Nova"; contador n/5;
  - "Preparando fotos…" (avisa o pai por `aoPreparar`);
  - prévias criadas uma vez e liberadas; bloqueio de soltar arquivo fora da área.
- **`components/ProgressoEnvio.tsx`** (`percentualDoEnvio`).
- **`Modal`** ganhou a prop `largo`.
- **CarroForm, EventoForm e ClubeForm:**
  - criação com o `EditorFotos` no formulário;
  - edição com carrossel das fotos atuais + botão "Editar fotos" (modal com o editor e "Salvar fotos") + um único "Salvar alterações".
- **EventoForm:** `exigirFuturo` compara data e hora com o momento atual e mostra o horário entendido; o seletor tem `min` (início ≥ agora na criação; término ≥ início). Usa `agoraParaInputDatetimeLocal()` de `utils/validacoes.ts`.
- **Garagem:** card com `fotoCapa` (o N+1 de detalhes saiu).
- **Carrossel** em CatalogoDetalhe e EventoDetalhe (classe `.detalhe-evento-fotos`). CarroDetalhe e ClubeDetalhe já usavam.
- **`UploadImagens`:** hoje só é usado na **AbaFoto** (modo `unico`). Já comprime, aceita lote parcial e libera as prévias.
- **`SecaoFotoInicial` e `SecaoFotoFinal`:** já comprimem (`prepararFoto`) e mostram "carregando" durante a preparação. **Ainda não têm câmera.**
- **APIs:**
  - `api/carros.ts`: `registrarCarro` (com progresso), `atualizarCarroParcial` (JSON), `salvarFotosCarro`;
  - `api/eventos.ts`: `criarEvento`, `atualizarEventoParcial` (JSON), `salvarFotosEvento`;
  - `api/clubes.ts`: `criarClube`, `editarClube` (JSON), `salvarFotosClube`.

### 4.3 Testes existentes

- **`FotosBaseIntegrationTest`:** 413 da soma das fotos (sem gravar arquivo), da parte `dados` e do JSON comum; fotos abaixo do limite aceitas; exclusão do carro apagando os arquivos; perfil com formato inválido (415); troca da foto de perfil apagando a anterior.
- **`FotosCarroIntegrationTest` (13):** ordem e capa; reordenar; trocar só uma posição; remover e misturar; lista vazia; 5 aceitas e 6 recusadas; URL de fora; contrato inválido; 403; PATCH não mexe nas fotos; capa na garagem; envios barrados sem gravar arquivo.
- **`FotosEventoIntegrationTest` (5):** inclui "evento hoje, daqui a 1 hora, aceito".
- **`ClubeIntegrationTest`:** fotos pelo endpoint novo; 6 recusadas sem gravar arquivo; só o administrador.
- **`TesteIntegracaoBase.arquivosNoStorage(pasta, idDono)`** conta os arquivos do dono no storage.
- **`EventoInscricaoIntegrationTest`:** usa datas relativas (`DIA_DO_EVENTO` = hoje + 1 ano), porque datas fixas quebravam quando o dia passava.

### 4.4 Fatos esclarecidos com o usuário

- Os 2 arquivos órfãos no RustFS (`colecionador/d4468c69…/25556c4f…_IMG_20240816_175750.jpg` e `06a90403…_IMG_20220507_225016.jpg`) vieram do **fluxo antigo da etapa 1** (substituir fotos sem apagar). O fluxo atual não gera órfãos, e há testes que provam isso. A varredura da etapa 5 vai removê-los. O usuário não pediu para apagá-los à mão.
- O bloqueio "deve começar no futuro" relatado pelo usuário **não foi reproduzido**: o backend e o relógio do Docker estão certos. A causa provável é o campo de horário em AM/PM. O formulário agora mostra o horário entendido; se acontecer de novo, pedir ao usuário o texto exato da mensagem.

---

## 5. Próximas etapas (pendentes)

### Etapa 4: fotos únicas (câmera e compressão)
- `SecaoFotoInicial` e `SecaoFotoFinal` (Frontend/src/components/servicos/): no celular (`pointer: coarse`), dois botões, **"Tirar foto"** (`capture="environment"`) e **"Galeria"**. A compressão já existe. As regras não mudam: 1 foto, foto inicial imutável (422), foto final uma por lado.
- `AbaFoto` (Frontend/src/pages/Perfil/AbaFoto.tsx) via `UploadImagens` modo `unico`: botão **"Tirar selfie"** (`capture="user"`, só com `pointer: coarse`). A compressão já existe. Continua sendo 1 foto; a anterior já é apagada no backend.
- Pode ajudar extrair um pequeno helper ou componente de "botões de origem da foto" para reaproveitar.
- **Testes do usuário:** no computador, regressão (envio de foto inicial, final e de perfil continua funcionando, agora comprimido). **No celular**, a câmera depende da decisão da seção 7.

### Etapa 5: varredura diária de órfãos (B7)
- `tasks/ArquivosOrfaosTask`: diária às 4h, ligada por `app.storage.limpeza-orfaos.habilitada` (variável nova no yaml, `.env`, `.env.example` e no yaml de teste; o yaml não tem valor padrão).
- Lista o storage (disco: percorrer `app.upload.dir`; S3: `ListObjectsV2` no prefixo `uploads/`).
- Junta **todas** as URLs referenciadas: fotos de carro, evento e clube; `Usuario.urlFotoPerfil_Usuario`; e as 6 colunas de foto de serviço (`ServicoMecanico.urlFotoInicial/urlFotoFinalEntusiasta/urlFotoFinalMecanico_ServicoMecanico` e as equivalentes `_ServicoGuincho`).
- Apaga o que **não** é referenciado e tem **mais de 24h**, com try/catch por arquivo (como a `ContaNaoVerificadaTask`).
- Para comparar URL com chave do storage, reaproveitar `FileStorageService.caminhoRelativoDaUrl` (hoje com visibilidade de pacote).
- **Testes:** órfão antigo é apagado, órfão recente (menos de 24h) é mantido, arquivo referenciado é mantido. O agendamento fica desligado no profile de teste, então o teste chama o método direto.

### Etapa 6: linguagem de usuário no resto do projeto (F6)
O CarroForm, o EventoForm e o ClubeForm já foram limpos. Falta:
- `pages/Perfil/AbaDados.tsx`: l.168 "Vazio no PATCH = manter a atual.", l.175 "Salvar alterações (PATCH)" e l.183 "Substituir tudo (PUT)". Deixar **um único "Salvar alterações"** (PATCH só com o que mudou).
- `pages/Organizador/EventoDetalhe.tsx`: l.179-180 ("Qualquer um dos 5 valores… sem validação de transição… task automática…") e l.202 ("o backend bloqueará com 409").
- `pages/Organizador/EventosOrganizador.tsx`: l.127 ("…backend… 409…").
- `pages/Servicos/NovoServico.tsx`: l.238 ("geocodificação bloqueante… o backend usa…").
- `pages/Servicos/ServicoDetalhe.tsx`: l.385 ("a regra final é do backend").
- `utils/erros.ts`: l.53 ("Verifique se o backend está no ar…").
- Fazer a busca final em JSX **visível**, ignorando comentários: `PATCH|PUT|backend|slot|foto1|@Future|409|422|geocodifica|máx|≥|\.\.[0-9]`.

Ao terminar cada etapa: atualizar a tabela de etapas e o checklist (seção 9) do `plano-acao-fotos.md` e a memória `plano-fotos`.

---

## 6. Contratos rápidos (referência)

```
POST /colecionador/carros            multipart: dados(JSON) + arquivos[] (ordem = ordem das fotos; 1ª = capa)
PATCH /colecionador/carros/{id}      JSON (só campos alterados)        — não mexe em fotos
PUT  /colecionador/carros/{id}       JSON (todos os dados)             — não mexe em fotos
PUT  /colecionador/carros/{id}/fotos multipart: dados={"fotos":["<url atual>","novo:0",...]} + arquivos[]
(idem /organizadores/eventos/{id}[/fotos]; /clubes/{id} é PUT JSON e /clubes/{id}/fotos é só do admin)
GET  /colecionador/carros            página com fotoCapa (fotosCarro vem vazia na listagem)
Limites: 5 fotos (422), 20MB por foto / 100MB soma (413), dados 1MB (413), requisição 101MB.
```

---

## 7. Decisões pendentes relacionadas

- **Rodar no celular** (decidido em 02/12/2026: **proxy reverso no nginx do frontend**). O front chama `/api/carshub` (relativo) e o nginx (`Frontend/nginx.conf`) repassa `/api/` ao backend, `/carshub-uploads/uploads/` ao RustFS e `/uploads/` ao backend; o Vite faz o mesmo em `npm run dev`. As URLs de foto passaram a ser relativas (`STORAGE_S3_URL_BASE` vazio = `/carshub-uploads`, dentro ou fora do Docker; `/uploads/...` no disco local). O formato antigo, com host e porta, não é mais aceito; o banco foi recriado do zero em 04/12/2026. No celular: `http://<IP do PC>:5173` (o `iniciar.ps1` mostra o IP; liberar a 5173 no firewall). O GPS do navegador exige HTTPS, então só funciona no celular com túnel/HTTPS. O que falta para o HTTPS completo está na seção 10 do `plano-acao-fotos.md`.
- **Teste de câmera no celular** ("Tirar foto" do carro, evento e clube, e as câmeras da etapa 4): liberado pelo proxy reverso (ver o item acima).
