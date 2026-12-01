package carshub.com.br.backend.config;

import carshub.com.br.backend.services.file.ValidadorFotos;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Teto contra abuso para o corpo das requisicoes SEM arquivo (JSON comum):
 * acima de app.requisicao.limite-dados -> 413. O Spring MVC nao tem esse
 * limite para JSON, e um corpo gigante seria lido inteiro na memoria.
 *
 * Complementa o RateLimitFilter: ele limita a REPETICAO (quantidade de
 * requisicoes), este limita o VOLUME (tamanho de cada uma). Envios multipart
 * ficam de fora: as fotos e a parte "dados" sao medidas pelo
 * LimiteTamanhoMultipartInterceptor, com limites proprios.
 *
 * Roda depois da cadeia de seguranca (ordem padrao), para a resposta 413 ja
 * sair com os cabecalhos de CORS e o front conseguir ler a mensagem.
 */
@Component
@Slf4j
public class LimiteCorpoRequisicaoFilter extends OncePerRequestFilter {

    private final long limiteEmBytes;

    public LimiteCorpoRequisicaoFilter(ValidadorFotos validadorFotos) {
        this.limiteEmBytes = validadorFotos.getLimiteDados().toBytes();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (ehMultipart(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        long tamanhoDeclarado = request.getContentLengthLong();
        if (tamanhoDeclarado > limiteEmBytes) {
            recusar(request, response);
            return;
        }

        // Sem Content-Length (envio em partes): le no maximo limite + 1 byte para decidir.
        if (tamanhoDeclarado < 0 && possuiCorpo(request)) {
            byte[] corpo = request.getInputStream().readNBytes((int) Math.min(Integer.MAX_VALUE - 1, limiteEmBytes) + 1);
            if (corpo.length > limiteEmBytes) {
                recusar(request, response);
                return;
            }
            filterChain.doFilter(new CorpoEmMemoria(request, corpo), response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static boolean ehMultipart(HttpServletRequest request) {
        String tipo = request.getContentType();
        return tipo != null && tipo.toLowerCase().startsWith("multipart/");
    }

    private static boolean possuiCorpo(HttpServletRequest request) {
        String metodo = request.getMethod();
        return "POST".equals(metodo) || "PUT".equals(metodo) || "PATCH".equals(metodo) || "DELETE".equals(metodo);
    }

    private void recusar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        log.warn("Corpo de requisição acima do limite recusado: {} {}", request.getMethod(), request.getRequestURI());
        response.setStatus(HttpStatus.CONTENT_TOO_LARGE.value());
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(ValidadorFotos.MENSAGEM_DADOS_EXCEDIDOS);
    }

    /** Requisicao com o corpo ja lido (para seguir na cadeia depois da medicao). */
    private static final class CorpoEmMemoria extends HttpServletRequestWrapper {

        private final byte[] corpo;

        CorpoEmMemoria(HttpServletRequest request, byte[] corpo) {
            super(request);
            this.corpo = corpo;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream origem = new ByteArrayInputStream(corpo);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return origem.read();
                }

                @Override
                public int read(byte[] destino, int inicio, int tamanho) {
                    return origem.read(destino, inicio, tamanho);
                }

                @Override
                public boolean isFinished() {
                    return origem.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                    throw new UnsupportedOperationException("Leitura assíncrona não suportada.");
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            String codificacao = getCharacterEncoding();
            Charset charset = codificacao != null ? Charset.forName(codificacao) : StandardCharsets.UTF_8;
            return new BufferedReader(new InputStreamReader(getInputStream(), charset));
        }

        @Override
        public int getContentLength() {
            return corpo.length;
        }

        @Override
        public long getContentLengthLong() {
            return corpo.length;
        }
    }
}
