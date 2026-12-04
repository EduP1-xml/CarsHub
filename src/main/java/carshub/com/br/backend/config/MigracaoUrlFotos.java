package carshub.com.br.backend.config;

import carshub.com.br.backend.services.file.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * FOTOS: na subida, reescreve as URLs de foto gravadas com outra base publica
 * (ex.: http://localhost:9000/carshub-uploads/uploads/x.jpg) para a base atual
 * (ex.: /carshub-uploads/uploads/x.jpg, servida pelo proxy do frontend).
 *
 * So age com o storage S3 e so em URLs que contem "/{bucket}/uploads/" e ainda
 * nao comecam pelo prefixo atual — e idempotente e nao toca URLs externas nem
 * as do disco local.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MigracaoUrlFotos implements ApplicationRunner {

    /** Todas as colunas que guardam URL de foto: listas, perfil e evidencias de servico. */
    static final List<String[]> COLUNAS = List.of(
            new String[]{"FotosCarro_Carro", "fotosCarro_Carro"},
            new String[]{"UrlFoto_Evento", "urlFotoEvento_Evento"},
            new String[]{"FotosClube_Clube", "urlFotoClube_Clube"},
            new String[]{"Usuario", "urlFotoPerfil_Usuario"},
            new String[]{"ServicoMecanico", "urlFotoInicial_ServicoMecanico"},
            new String[]{"ServicoMecanico", "urlFotoFinalEntusiasta_ServicoMecanico"},
            new String[]{"ServicoMecanico", "urlFotoFinalMecanico_ServicoMecanico"},
            new String[]{"ServicoGuincho", "urlFotoInicial_ServicoGuincho"},
            new String[]{"ServicoGuincho", "urlFotoFinalEntusiasta_ServicoGuincho"},
            new String[]{"ServicoGuincho", "urlFotoFinalGuincho_ServicoGuincho"});

    private final FileStorageService fileStorageService;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        fileStorageService.prefixoUrlFotosS3().ifPresent(prefixo -> {
            try {
                int alteradas = reescrever(prefixo.marcador(), prefixo.prefixoAtual());
                if (alteradas > 0) {
                    log.info("{} URL(s) de foto atualizada(s) para o endereço {}.", alteradas, prefixo.prefixoAtual());
                }
            } catch (DataAccessException ex) {
                log.error("Não foi possível atualizar o endereço das fotos: {}", ex.getMostSpecificCause().getMessage());
            }
        });
    }

    /**
     * Troca tudo o que vem antes de {@code marcador} por {@code prefixoAtual}.
     * Ex.: marcador "/carshub-uploads/uploads/", prefixo "/carshub-uploads/uploads/".
     */
    public int reescrever(String marcador, String prefixoAtual) {
        int total = 0;
        for (String[] coluna : COLUNAS) {
            total += jdbcTemplate.update("""
                    UPDATE %1$s
                       SET %2$s = CONCAT(?, SUBSTRING(%2$s, LOCATE(?, %2$s) + CHAR_LENGTH(?)))
                     WHERE LOCATE(?, %2$s) > 0
                       AND LEFT(%2$s, CHAR_LENGTH(?)) <> ?
                    """.formatted(coluna[0], coluna[1]),
                    prefixoAtual, marcador, marcador, marcador, prefixoAtual, prefixoAtual);
        }
        return total;
    }
}
