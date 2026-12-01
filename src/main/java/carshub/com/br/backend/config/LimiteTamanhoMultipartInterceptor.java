package carshub.com.br.backend.config;

import carshub.com.br.backend.services.file.ValidadorFotos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.WebUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * FOTOS (limites de tamanho): roda em TODO envio multipart, depois do parse e
 * antes do controller, para que nenhuma rota de upload esqueca a regra.
 *
 *   - cada foto ate spring.servlet.multipart.max-file-size;
 *   - a SOMA das fotos (todas as partes de arquivo, menos "dados") ate
 *     app.fotos.tamanho-maximo-total;
 *   - a parte "dados" (JSON) ate app.requisicao.limite-dados.
 *
 * Assim os dados do formulario nao consomem a cota das fotos. A excecao lancada
 * aqui passa pelo GlobalException (413).
 */
@Component
@RequiredArgsConstructor
public class LimiteTamanhoMultipartInterceptor implements HandlerInterceptor {

    static final String PARTE_DADOS = "dados";

    private final ValidadorFotos validadorFotos;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        MultipartHttpServletRequest multipart = WebUtils.getNativeRequest(request, MultipartHttpServletRequest.class);
        if (multipart == null) {
            return true;
        }

        validadorFotos.validarTamanhoDosDados(tamanhoDaParteDados(multipart));

        List<MultipartFile> fotos = new ArrayList<>();
        for (Map.Entry<String, List<MultipartFile>> parte : multipart.getMultiFileMap().entrySet()) {
            if (!PARTE_DADOS.equals(parte.getKey())) {
                fotos.addAll(parte.getValue());
            }
        }
        validadorFotos.validarTamanhoDasFotos(fotos);
        return true;
    }

    /**
     * O front manda "dados" como Blob (parte de arquivo); clientes como o
     * Postman podem mandar como campo de texto. Os dois casos sao medidos.
     */
    private long tamanhoDaParteDados(MultipartHttpServletRequest multipart) throws Exception {
        MultipartFile comoArquivo = multipart.getFile(PARTE_DADOS);
        if (comoArquivo != null) {
            return comoArquivo.getSize();
        }
        try {
            Part comoParte = multipart.getPart(PARTE_DADOS);
            if (comoParte != null) {
                return comoParte.getSize();
            }
        } catch (IllegalStateException | UnsupportedOperationException semPartes) {
            // Requisicao sem suporte a Part (ex.: mock): cai no parametro de texto.
        }
        String comoTexto = multipart.getParameter(PARTE_DADOS);
        return comoTexto == null ? 0 : comoTexto.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
    }
}
