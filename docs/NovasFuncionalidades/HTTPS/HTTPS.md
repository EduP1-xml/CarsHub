# HTTPS: o que já existe e o que falta

> **Status:** documento de base em 04/12/2026. O **proxy reverso no nginx** está implementado e commitado (7c44dfa). **O HTTPS ainda não foi implementado.**
> Use este documento para planejar o HTTPS no plan mode. As decisões em aberto estão na seção 5.
> **Revisado em 10/12/2026** contra o código atual. Todos os itens da seção 3 continuam pendentes:
> - sem `forward-headers-strategy`;
> - cookie CSRF sem `Secure`;
> - portas 3307/8080/9000/9001 publicadas;
> - nginx só na porta 80.
>
> O frontend usa domínios externos apenas em links do Google Maps, que não afetam a CSP. Nenhuma implementação posterior impede o plano. **Outros planos dependem dele:** o "GPS automático" do C1 no [plano de UI/UX](../../plano-acao-ui-ux-mobile.md) e o HTTP/2 da [comunicação em tempo real](../Comunicacao/Comunicacao-tempo-real.md).

---

## 1. O que já existe

### 1.1 Proxy reverso no nginx do frontend
**Antes**, o navegador falava com três endereços: a página na porta 5173, a API na 8080 e as fotos (RustFS/S3) na 9000. Como a página e a API tinham origens diferentes, o backend precisava liberar CORS para cada origem. O celular, por sua vez, não alcançava `localhost:8080`, que só existe no próprio PC.

**Agora**, o navegador fala **só com o nginx** do container do frontend. O nginx repassa cada caminho para o container certo pela rede interna do Docker:

```
navegador ──► nginx :5173 ──┬─ /api/...                     ──► backend:8080
                            ├─ /carshub-uploads/uploads/... ──► rustfs:9000
                            ├─ /uploads/...                 ──► backend:8080 (disco local)
                            └─ resto                        ──► arquivos do React (SPA)
```

Isso é o **proxy reverso**: um servidor na frente dos outros, que recebe tudo e encaminha. Para o navegador existe um endereço só, e **mesma origem dispensa CORS**.

O que cada parte do [Frontend/nginx.conf](../../../Frontend/nginx.conf) faz:

| Diretiva | Para que serve |
|---|---|
| `location /api/` + `proxy_pass $backend` | Repassa a API ao Spring Boot. |
| `proxy_set_header Host $http_host` | Repassa o endereço original (ex.: `192.168.1.8:5173`). O Spring compara esse endereço com o `Origin` do navegador e reconhece a mesma origem. Sem isso, ele veria `backend:8080` e recusaria por CORS. |
| `X-Real-IP` e `X-Forwarded-For` | IP real do usuário. Sem eles, todos chegariam com o IP do nginx, e o limite de requisições (`RateLimitFilter`) e a auditoria tratariam todos como uma pessoa só. |
| `X-Forwarded-Proto`, `-Host` e `-Port` (com os dois `map`) | Protocolo, endereço e porta que o navegador usou. Atrás de um túnel HTTPS, o `map` aproveita o `X-Forwarded-Proto` que o túnel já envia. **O Spring ainda não lê esses cabeçalhos** (seção 3.3). |
| `client_max_body_size 101m` | O padrão do nginx é 1MB, que bloquearia o envio de fotos (erro 413). Está igual ao limite do backend: 5 fotos de 20MB mais os dados. |
| `resolver 127.0.0.11` + endereço numa variável | Usa o DNS interno do Docker na hora de cada requisição. Se o backend for recriado com outro IP, o proxy continua funcionando sem reiniciar o frontend. |
| `proxy_read_timeout` / `proxy_send_timeout 120s` | Folga para enviar fotos grandes em conexão lenta (celular). |
| `location /carshub-uploads/uploads/` | Serve as fotos do bucket. Só a pasta pública: a listagem do bucket não fica exposta. |
| `location /` + `try_files ... /index.html` | Rotas do React (SPA) caem no `index.html`. |

### 1.2 Proxy equivalente no Vite (desenvolvimento)
Em [Frontend/vite.config.ts](../../../Frontend/vite.config.ts), o `npm run dev` faz o mesmo repasse: `/api` e `/uploads` vão para `localhost:8080`, e `/carshub-uploads/uploads` vai para `localhost:9000`. O `host: true` permite abrir o servidor de desenvolvimento pelo IP da rede.

### 1.3 URLs relativas
- O front chama a API por `API_BASE = '/api/carshub'` ([client.ts](../../../Frontend/src/api/client.ts)), sem `http://localhost:8080`.
- As fotos são gravadas com URL relativa:
  - `/carshub-uploads/uploads/...` no S3. Com `STORAGE_S3_URL_BASE` vazio, a base é `/{bucket}`, dentro ou fora do Docker; o [docker-compose.yaml](../../../docker-compose.yaml) ainda declara o valor explicitamente. Só se preenche para uma base diferente de propósito (ex.: CDN);
  - `/uploads/...` no disco local ([FileStorageService.java](../../../src/main/java/carshub/com/br/backend/services/file/FileStorageService.java)).
- Só o formato relativo é aceito: uma URL com host ou porta não é reconhecida como foto do storage. O banco foi recriado do zero em 04/12/2026, e a antiga migração de URLs absolutas foi removida.

**Por que isso importa para o HTTPS:** com todas as URLs relativas, não existe "conteúdo misto" (página em HTTPS carregando algo por HTTP). Quando o HTTPS entrar, tudo passa a usar o mesmo protocolo da página.

### 1.4 Acesso pelo celular (estado atual)
- O celular abre `http://<IP do PC>:5173` na mesma rede Wi-Fi. O [iniciar.ps1](../../../iniciar.ps1) mostra esse endereço.
- O firewall do Windows precisa liberar a porta 5173 no perfil Privado, e a rede Wi-Fi precisa estar marcada como Privada.

---

## 2. Por que ainda não é HTTPS e o que isso impede

**O que não funciona sem HTTPS:**
- **Localização (GPS):** o navegador só libera `navigator.geolocation` em **contexto seguro**, isto é, HTTPS ou `localhost`. Pelo IP da rede, os botões "Usar meu GPS" (perfil, novo serviço, painel do prestador) falham no celular.
- **Recursos que dependem de contexto seguro no futuro:** acesso direto à câmera (`getUserMedia`), notificações push, service worker (PWA) e área de transferência.
- **HTTP/2:** os navegadores só usam HTTP/2 com HTTPS. Isso importa para a comunicação em tempo real por SSE, porque o HTTP/1.1 limita 6 conexões por endereço (ver [Comunicacao-tempo-real.md](../Comunicacao/Comunicacao-tempo-real.md)).

**Riscos do HTTP:**
- Senhas, tokens JWT, dados pessoais e fotos trafegam **em texto aberto**. Qualquer um na mesma rede (Wi-Fi público, por exemplo) pode ler ou alterar.
- Hoje os tokens ficam no `localStorage` e vão no cabeçalho `Authorization` a cada requisição. Sem HTTPS, quem intercepta uma requisição consegue o token.

**O que já funciona por HTTP:** o `<input capture>` usado nas fotos (ele abre o app de câmera nativo do celular), login, navegação e envio de fotos.

---

## 3. O que falta para o HTTPS completo

### 3.1 Certificado
- **Produção:** Let's Encrypt, gratuito e com renovação automática a cada 90 dias. Pode ser feito com certbot, com um proxy que emite sozinho (Caddy, Traefik) ou com o certificado do provedor de hospedagem ou CDN.
- **Desenvolvimento e rede local:** `mkcert`, que cria uma autoridade certificadora local e um certificado para `localhost` e para o IP da máquina. Para o celular confiar, é preciso instalar essa autoridade nele. No iPhone, isso inclui ativar a confiança em Ajustes > Geral > Sobre > Ajustes de Confiança de Certificado.
- **Nunca** versionar a chave privada do certificado. Ela fica fora do git, como o `.env`.

### 3.2 TLS no nginx
- `listen 443 ssl;` com `http2 on;` e `ssl_certificate`/`ssl_certificate_key` apontando para arquivos montados por volume (não copiados para a imagem).
- Um `server` na porta 80 que só redireciona para HTTPS (`return 301 https://$host$request_uri;`).
- Só TLS 1.2 e 1.3.
- No compose, expor a porta 443 do container do frontend.

### 3.3 Spring precisa saber que a conexão original era HTTPS
- O TLS termina no nginx, então o Spring recebe HTTP puro. Para ele enxergar o protocolo e a porta originais: `server.forward-headers-strategy: native` no [application.yaml](../../../src/main/resources/application.yaml). O nginx **já envia** `X-Forwarded-Proto` e `X-Forwarded-Port`.
- **Sem isso, o HTTPS quebra as requisições:** o navegador envia `Origin: https://...`, o Spring se vê em `http://...`, não reconhece a mesma origem e recusa por CORS. O mesmo acontece hoje com um túnel HTTPS (seção 4).
- Esse ajuste só é seguro **se o backend não for acessível diretamente** (seção 3.6). Senão, alguém poderia forjar os cabeçalhos `X-Forwarded-*`.

### 3.4 Cookies com `Secure`
- **Cookie de CSRF:** em [SecurityConfigurations.java](../../../src/main/java/carshub/com/br/backend/config/SecurityConfigurations.java), acrescentar `.secure(true)` ao `setCookieCustomizer` (hoje só tem `sameSite("Lax")`). O próprio código já tem um comentário pedindo isso para produção.
- **No front:** em [client.ts](../../../Frontend/src/api/client.ts), o cookie `XSRF-TOKEN` é regravado com `document.cookie`. É preciso acrescentar `; Secure` quando a página estiver em HTTPS.
- **Ambiente local:** se o desenvolvimento continuar em HTTP, o `Secure` precisa ser **configurável**. Um cookie `Secure` não é gravado em HTTP fora do `localhost`, e o login pelo IP pararia de funcionar.
- **Mudança de autenticação:** a nova autenticação, planejada em outra sessão, pode passar a usar cookie HttpOnly para os tokens. Ele também precisa ser `Secure` e `SameSite`.

### 3.5 HSTS
- O cabeçalho `Strict-Transport-Security: max-age=...; includeSubDomains` diz ao navegador para nunca mais usar HTTP naquele domínio.
- Comece com um `max-age` curto (por exemplo, 1 dia) e aumente depois de validar, porque o HSTS é difícil de desfazer.
- **Não** ativar em `localhost` nem no IP da rede local.

### 3.6 Fechar as portas internas
Hoje o [docker-compose.yaml](../../../docker-compose.yaml) publica `3307` (MySQL), `8080` (backend), `9000` (S3) e `9001` (console do RustFS). Em produção, **só o nginx** fica exposto (80 e 443). O resto conversa pela rede interna do Docker. Isso:
- impede acesso direto ao banco, ao storage e à API sem passar pelo proxy;
- torna seguro confiar nos cabeçalhos `X-Forwarded-*` (seção 3.3).

**Sugestão:** um compose de produção separado (ou um override), mantendo as portas abertas no ambiente de desenvolvimento.

### 3.7 `FRONTEND_URL`
Atualizar para a origem `https://` do domínio. Com mesma origem, o CORS quase não é usado, mas a variável continua valendo para links em e-mails e para origens extras.

### 3.8 Cabeçalhos de segurança no nginx
- `X-Content-Type-Options: nosniff`;
- `Referrer-Policy: strict-origin-when-cross-origin`;
- `X-Frame-Options: DENY` (ou `frame-ancestors` na CSP);
- `Permissions-Policy`, liberando só `geolocation` e `camera` para a própria origem;
- **Content-Security-Policy:** começar em modo `Report-Only` para não quebrar a aplicação e endurecer depois.

### 3.9 Checklist
- [ ] Certificado: mkcert em desenvolvimento / Let's Encrypt em produção
- [ ] nginx: `listen 443 ssl`, `http2`, redirecionamento 80 → 443, TLS 1.2+
- [ ] Spring: `server.forward-headers-strategy: native`
- [ ] Cookie CSRF `Secure` (backend) e `; Secure` no `document.cookie` (front), configurável por ambiente
- [ ] HSTS (só no domínio real, `max-age` progressivo)
- [ ] Compose de produção expondo só o nginx
- [ ] `FRONTEND_URL` em `https://`
- [ ] Cabeçalhos de segurança e CSP
- [ ] Teste: GPS no celular, login, envio de fotos e as fotos antigas carregando

---

## 4. Formas de testar HTTPS no celular

| Opção | Como | Prós | Contras |
|---|---|---|---|
| **Túnel** (`cloudflared` ou `ngrok`) | `cloudflared tunnel --url http://localhost:5173` gera um `https://....trycloudflare.com` | Não precisa de certificado nem de firewall; funciona fora da rede local | Expõe a aplicação na internet enquanto estiver aberto; o endereço muda a cada execução. **Depende da seção 3.3**: sem o `forward-headers-strategy`, o Spring recusa as requisições que alteram dados (CORS) |
| **mkcert na rede local** | Certificado para o IP do PC no nginx; autoridade instalada no celular | Mais próximo da produção; não sai da rede local | Instalar a autoridade no celular; o certificado vale para um IP fixo |
| **Depuração USB** (Android) | `chrome://inspect` + *port forwarding* da 5173 | No celular, `localhost` conta como contexto seguro: o GPS funciona sem certificado; o console fica visível no PC | Só Android com Chrome; precisa do cabo |
| **Emulação no DevTools** | Modo dispositivo do Chrome ou do Firefox | Rápido para layout e `pointer: coarse` | Não é um celular de verdade: sem câmera nem GPS reais |

**Sugestão:** o túnel para validar o GPS logo depois da seção 3.3; o mkcert quando o TLS do nginx estiver pronto.

---

## 5. Decisões em aberto (para o plan mode)

1. **Ambiente-alvo:** só desenvolvimento e testes no celular por enquanto, ou já preparar a produção (domínio e hospedagem)?
2. **Origem do certificado:** mkcert local, Let's Encrypt (certbot ou um proxy que emite sozinho) ou o certificado do provedor?
3. **Onde termina o TLS:** no nginx do frontend (como está desenhado aqui) ou num proxy/CDN na frente dele?
4. **Ambiente local:** continua em HTTP (com `Secure` configurável) ou passa também a HTTPS com mkcert?
5. **Compose de produção:** arquivo separado ou override?
6. **Ordem em relação às outras frentes:** HTTPS antes ou depois da mudança de autenticação? Junto com a comunicação em tempo real (SSE + HTTP/2)?
7. **CSP:** entra na primeira versão (em modo `Report-Only`) ou numa etapa seguinte?
