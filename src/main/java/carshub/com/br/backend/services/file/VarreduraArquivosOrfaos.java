package carshub.com.br.backend.services.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * FOTOS (orfaos): apaga do storage os arquivos que nenhuma coluna de foto do
 * banco referencia (ColunasDeFoto) e que tem mais que a idade minima. A folga
 * protege uploads em andamento: o arquivo e gravado antes do commit que salva a
 * URL dele.
 *
 * Seguranca, na ordem:
 *  1. lista o storage e SO DEPOIS le as referencias (uma URL salva nesse meio
 *     tempo ainda protege o arquivo);
 *  2. se a listagem ou a leitura do banco falhar, nada e apagado (a excecao sobe);
 *  3. cada exclusao e independente: uma falha nao interrompe as demais.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VarreduraArquivosOrfaos {

    private final FileStorageService fileStorageService;
    private final JdbcTemplate jdbcTemplate;

    public record Resultado(int analisados, int removidos, int falhas) {
    }

    /**
     * @param subpasta  pasta dentro de uploads/ a varrer ("" = todas)
     * @param idadeMinima arquivos mais novos que isso nunca sao apagados
     */
    public Resultado varrer(String subpasta, Duration idadeMinima) {
        List<FileStorageService.ArquivoArmazenado> arquivos = fileStorageService.listarArquivos(subpasta);
        if (arquivos.isEmpty()) {
            return new Resultado(0, 0, 0);
        }

        Set<String> referenciados = carregarReferencias();
        Instant limite = Instant.now().minus(idadeMinima);

        int removidos = 0;
        int falhas = 0;
        for (FileStorageService.ArquivoArmazenado arquivo : arquivos) {
            if (referenciados.contains(arquivo.caminhoRelativo())) {
                continue;
            }
            if (arquivo.modificadoEm() == null || !arquivo.modificadoEm().isBefore(limite)) {
                continue;
            }
            try {
                if (fileStorageService.excluirCaminho(arquivo.caminhoRelativo())) {
                    removidos++;
                    log.debug("Arquivo órfão removido: {}", arquivo.caminhoRelativo());
                } else {
                    falhas++;
                }
            } catch (RuntimeException ex) {
                falhas++;
                log.warn("Não foi possível remover o arquivo órfão {}: {}", arquivo.caminhoRelativo(), ex.getMessage());
            }
        }
        return new Resultado(arquivos.size(), removidos, falhas);
    }

    /** Caminho relativo (tipoUsuario/idUsuario/nome) de todas as URLs de foto gravadas no banco. */
    private Set<String> carregarReferencias() {
        Set<String> chaves = new HashSet<>();
        for (ColunasDeFoto.Coluna coluna : ColunasDeFoto.TODAS) {
            List<String> urls = jdbcTemplate.queryForList(
                    "SELECT %2$s FROM %1$s WHERE %2$s IS NOT NULL".formatted(coluna.tabela(), coluna.coluna()),
                    String.class);
            for (String url : urls) {
                fileStorageService.caminhoRelativoDaUrl(url).ifPresent(chaves::add);
            }
        }
        return chaves;
    }
}
