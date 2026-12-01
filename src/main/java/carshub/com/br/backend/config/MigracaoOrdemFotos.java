package carshub.com.br.backend.config;

import carshub.com.br.backend.services.file.NormalizadorOrdemFotos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

/**
 * FOTOS: na subida, deixa a ordem das fotos pronta para o @OrderColumn.
 *
 * O ddl-auto: update cria as colunas ordemFoto_Carro/_Evento/_Clube, mas nao
 * preenche a posicao das fotos que ja existiam. Esta migracao faz isso sozinha
 * (e idempotente: sem nada a corrigir, nao altera nenhuma linha), entao o
 * Docker e a IDE nao dependem de um script SQL manual.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MigracaoOrdemFotos implements ApplicationRunner {

    private final NormalizadorOrdemFotos normalizador;

    @Override
    public void run(ApplicationArguments args) {
        try {
            int corrigidos = normalizador.normalizar();
            if (corrigidos > 0) {
                log.info("Ordem das fotos preenchida/corrigida em {} carro(s)/evento(s)/clube(s).", corrigidos);
            }
        } catch (DataAccessException ex) {
            log.error("""
                    ==================================================================
                    Não foi possível preparar a ordem das fotos: {}
                    As listas de fotos antigas podem carregar fora de ordem.
                    ==================================================================""",
                    ex.getMostSpecificCause().getMessage());
        }
    }
}
