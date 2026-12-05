package carshub.com.br.backend.services.file;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FOTOS: base publica das fotos no S3. Sem STORAGE_S3_URL_BASE a URL e RELATIVA
 * ("/{bucket}"), dentro ou fora do Docker; nunca o endereco interno do storage.
 * Teste unitario: so le a configuracao, nao conecta no S3.
 */
class BaseUrlS3Test {

    private static FileStorageService storage(String endpoint, String urlBase) {
        FileStorageService servico = new FileStorageService(null);
        ReflectionTestUtils.setField(servico, "s3Endpoint", endpoint);
        ReflectionTestUtils.setField(servico, "s3Bucket", "carshub-uploads");
        ReflectionTestUtils.setField(servico, "s3UrlBase", urlBase);
        return servico;
    }

    @Test
    @DisplayName("URL base vazia: base relativa /{bucket}, sem host nem porta do storage")
    void baseVaziaERelativa() {
        FileStorageService servico = storage("http://localhost:9000", "");

        assertThat(servico.baseUrlS3()).isEqualTo("/carshub-uploads");
        assertThat(servico.caminhoRelativoDaUrl("/carshub-uploads/uploads/colecionador/1/a.jpg"))
                .contains("colecionador/1/a.jpg");
    }

    @Test
    @DisplayName("formato antigo (endereco do storage com host e porta) nao e aceito")
    void formatoAntigoRecusado() {
        FileStorageService servico = storage("http://localhost:9000", "");

        assertThat(servico.caminhoRelativoDaUrl("http://localhost:9000/carshub-uploads/uploads/colecionador/1/a.jpg"))
                .isEmpty();
    }

    @Test
    @DisplayName("URL base informada (ex.: CDN) e respeitada, sem barra duplicada no fim")
    void baseInformadaERespeitada() {
        FileStorageService servico = storage("http://rustfs:9000", "https://cdn.exemplo.com/fotos/");

        assertThat(servico.baseUrlS3()).isEqualTo("https://cdn.exemplo.com/fotos");
        assertThat(servico.caminhoRelativoDaUrl("https://cdn.exemplo.com/fotos/uploads/a/b.jpg")).contains("a/b.jpg");
    }
}
