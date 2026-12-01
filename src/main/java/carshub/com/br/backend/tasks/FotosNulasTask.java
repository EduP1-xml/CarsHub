package carshub.com.br.backend.tasks;

import carshub.com.br.backend.services.file.NormalizadorOrdemFotos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * FOTOS: de hora em hora, apaga as linhas de foto com URL nula (criadas pela
 * antiga troca de foto por posicao) em carro, evento e clube e renumera a
 * ordem que sobrou (0..n-1), para a capa continuar sendo a posicao 0.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FotosNulasTask {

    private final NormalizadorOrdemFotos normalizador;

    /** Formato do cron: segundo minuto hora dia-do-mes mes dia-da-semana */
    @Scheduled(cron = "0 0 * * * *")
    public void removerFotosNulas() {
        int corrigidos = normalizador.normalizar();
        if (corrigidos > 0) {
            log.info("Fotos nulas removidas e ordem renumerada em {} carro(s)/evento(s)/clube(s).", corrigidos);
        }
    }
}
