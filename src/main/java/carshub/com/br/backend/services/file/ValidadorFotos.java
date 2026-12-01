package carshub.com.br.backend.services.file;

import carshub.com.br.backend.exceptions.RegraDeNegocioException;
import carshub.com.br.backend.exceptions.TamanhoExcedidoException;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;

/**
 * FOTOS: lugar UNICO das regras de quantidade e tamanho das fotos de carro,
 * evento e clube (o frontend espelha os valores em utils/fotos.ts).
 *
 *   - app.fotos.maximo .................. quantidade por carro/evento/clube;
 *   - spring.servlet.multipart.max-file-size  tamanho de CADA foto;
 *   - app.fotos.tamanho-maximo-total .... soma das fotos de UM envio;
 *   - app.requisicao.limite-dados ....... teto dos dados (JSON / parte "dados").
 *
 * A foto de perfil continua com 1 foto e nao passa pela regra de quantidade.
 */
@Component
@Getter
public class ValidadorFotos {

    /** Mensagem generica: quem esta abusando nao precisa saber o limite exato. */
    public static final String MENSAGEM_DADOS_EXCEDIDOS = "A requisição excede o tamanho permitido.";

    private final int maximo;
    private final DataSize tamanhoMaximoFoto;
    private final DataSize tamanhoMaximoTotal;
    private final DataSize limiteDados;

    public ValidadorFotos(
            @Value("${app.fotos.maximo}") int maximo,
            @Value("${spring.servlet.multipart.max-file-size}") DataSize tamanhoMaximoFoto,
            @Value("${app.fotos.tamanho-maximo-total}") DataSize tamanhoMaximoTotal,
            @Value("${app.requisicao.limite-dados}") DataSize limiteDados) {
        this.maximo = maximo;
        this.tamanhoMaximoFoto = tamanhoMaximoFoto;
        this.tamanhoMaximoTotal = tamanhoMaximoTotal;
        this.limiteDados = limiteDados;
    }

    /** Total final de fotos da entidade acima do limite -> 422. */
    public void validarQuantidade(int total) {
        if (total > maximo) {
            throw new RegraDeNegocioException("É permitido enviar no máximo " + maximo + " fotos.");
        }
    }

    /** Arquivos nao vazios de um envio (partes multipart vazias sao ignoradas). */
    public static long contarArquivos(Collection<MultipartFile> arquivos) {
        if (arquivos == null) {
            return 0;
        }
        return arquivos.stream().filter(arquivo -> arquivo != null && !arquivo.isEmpty()).count();
    }

    /**
     * Cada foto ate o limite por foto e a SOMA das fotos ate o limite por envio
     * (so as fotos; os dados do formulario nao entram na conta) -> 413.
     */
    public void validarTamanhoDasFotos(Collection<MultipartFile> fotos) {
        long soma = 0;
        for (MultipartFile foto : fotos) {
            if (foto == null) {
                continue;
            }
            if (foto.getSize() > tamanhoMaximoFoto.toBytes()) {
                throw new TamanhoExcedidoException(mensagemFotoExcedida());
            }
            soma += foto.getSize();
        }
        if (soma > tamanhoMaximoTotal.toBytes()) {
            throw new TamanhoExcedidoException(
                    "O conjunto de fotos excede o limite de " + descrever(tamanhoMaximoTotal) + " por envio.");
        }
    }

    /** Parte "dados" (JSON) do multipart acima do teto contra abuso -> 413. */
    public void validarTamanhoDosDados(long tamanhoEmBytes) {
        if (tamanhoEmBytes > limiteDados.toBytes()) {
            throw new TamanhoExcedidoException(MENSAGEM_DADOS_EXCEDIDOS);
        }
    }

    public String mensagemFotoExcedida() {
        return "A foto excede o limite de " + descrever(tamanhoMaximoFoto) + ".";
    }

    /** 20971520 bytes -> "20MB"; 65536 -> "64KB" (texto para o usuario). */
    public static String descrever(DataSize tamanho) {
        long bytes = tamanho.toBytes();
        if (bytes >= DataSize.ofMegabytes(1).toBytes() && bytes % DataSize.ofMegabytes(1).toBytes() == 0) {
            return tamanho.toMegabytes() + "MB";
        }
        if (bytes >= DataSize.ofKilobytes(1).toBytes() && bytes % DataSize.ofKilobytes(1).toBytes() == 0) {
            return tamanho.toKilobytes() + "KB";
        }
        return bytes + " bytes";
    }
}
