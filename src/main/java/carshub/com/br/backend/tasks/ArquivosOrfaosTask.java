package carshub.com.br.backend.tasks;

import carshub.com.br.backend.services.file.VarreduraArquivosOrfaos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * FOTOS: varredura de arquivos orfaos no storage (S3 ou disco), no horario do cron configurado.
 *
 * A exclusao imediata (apos o commit) ja cobre foto trocada/removida e entidade
 * excluida. Esta varredura pega o que escapou: arquivos anteriores a essa regra,
 * falha do storage na hora de apagar, anonimizacao da LGPD e quedas do servidor
 * no meio de um envio. So apaga arquivo NAO referenciado no banco e mais velho
 * que a idade minima (padrao 24h). Desligavel por app.storage.limpeza-orfaos.habilitada.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ArquivosOrfaosTask {

    private final VarreduraArquivosOrfaos varredura;

    @Value("${app.storage.limpeza-orfaos.habilitada}")
    private boolean habilitada;

    @Value("${app.storage.limpeza-orfaos.idade-minima-horas}")
    private long idadeMinimaHoras;

    /**
     * Horario configuravel (app.storage.limpeza-orfaos.cron). Padrao do .env.example:
     * todos os dias as 04:00, depois das limpezas das 03:00, que podem gerar orfaos.
     * Formato do cron: segundo minuto hora dia-do-mes mes dia-da-semana
     */
    @Scheduled(cron = "${app.storage.limpeza-orfaos.cron}")
    public void removerArquivosOrfaos() {
        if (!habilitada) {
            return;
        }
        try {
            VarreduraArquivosOrfaos.Resultado resultado = varredura.varrer("", Duration.ofHours(idadeMinimaHoras));
            log.info("Varredura de arquivos órfãos concluída: {} arquivo(s) analisado(s), {} removido(s), {} falha(s).",
                    resultado.analisados(), resultado.removidos(), resultado.falhas());
        } catch (RuntimeException ex) {
            // Storage ou banco fora do ar: nada foi apagado; tenta de novo amanha.
            log.error("Varredura de arquivos órfãos interrompida, nenhum arquivo foi apagado: {}", ex.getMessage());
        }
    }
}
