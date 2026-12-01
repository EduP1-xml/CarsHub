package carshub.com.br.backend.services.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * FOTOS: mantem as listas de fotos de carro, evento e clube no formato que o
 * @OrderColumn espera — sem URL nula e com a ordem 0..n-1, sem repeticao nem
 * buraco. Sem isso, o Hibernate devolveria null nas posicoes faltantes (ou
 * perderia fotos com a mesma posicao) ao carregar a lista.
 *
 * Usado em dois momentos:
 *   - na SUBIDA (MigracaoOrdemFotos): preenche a ordem das fotos gravadas antes
 *     da coluna de ordem existir — sem script manual;
 *   - de HORA EM HORA (FotosNulasTask): apaga as linhas com URL nula (heranca da
 *     antiga troca de foto por posicao) e renumera a ordem que sobrou.
 *
 * So as entidades com algum problema sao tocadas. Cada uma e corrigida na sua
 * propria transacao (le as URLs validas na ordem atual, apaga e regrava 0..n-1).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NormalizadorOrdemFotos {

    /** Tabela da @ElementCollection: dono (FK), URL e posicao. */
    record TabelaFotos(String tabela, String colunaDono, String colunaUrl, String colunaOrdem) {
    }

    static final List<TabelaFotos> TABELAS = List.of(
            new TabelaFotos("FotosCarro_Carro", "idCarro_Carro", "fotosCarro_Carro", "ordemFoto_Carro"),
            new TabelaFotos("UrlFoto_Evento", "id_Evento", "urlFotoEvento_Evento", "ordemFoto_Evento"),
            new TabelaFotos("FotosClube_Clube", "idClube_Clube", "urlFotoClube_Clube", "ordemFoto_Clube"));

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    /** Devolve quantos carros/eventos/clubes tiveram a lista de fotos corrigida. */
    public int normalizar() {
        int corrigidos = 0;
        for (TabelaFotos tabela : TABELAS) {
            corrigidos += normalizar(tabela);
        }
        return corrigidos;
    }

    private int normalizar(TabelaFotos t) {
        // Dono com URL nula, posicao nula, posicao repetida ou fora de 0..n-1.
        List<byte[]> donosComProblema = jdbcTemplate.queryForList("""
                SELECT %2$s FROM %1$s
                 GROUP BY %2$s
                HAVING SUM(%3$s IS NULL) > 0
                    OR SUM(%4$s IS NULL) > 0
                    OR COUNT(DISTINCT %4$s) <> COUNT(*)
                    OR MIN(%4$s) <> 0
                    OR MAX(%4$s) <> COUNT(*) - 1
                """.formatted(t.tabela(), t.colunaDono(), t.colunaUrl(), t.colunaOrdem()), byte[].class);

        int corrigidos = 0;
        for (byte[] dono : donosComProblema) {
            try {
                transactionTemplate.executeWithoutResult(status -> renumerar(t, dono));
                corrigidos++;
            } catch (RuntimeException ex) {
                log.error("Não foi possível normalizar as fotos em {}: {}", t.tabela(), ex.getMessage());
            }
        }
        return corrigidos;
    }

    private void renumerar(TabelaFotos t, byte[] dono) {
        // Ordem atual preservada; posicoes nulas vao para o fim. FOR UPDATE trava a lista do dono.
        List<String> urls = jdbcTemplate.queryForList("""
                SELECT %3$s FROM %1$s
                 WHERE %2$s = ? AND %3$s IS NOT NULL
                 ORDER BY %4$s IS NULL, %4$s
                 FOR UPDATE
                """.formatted(t.tabela(), t.colunaDono(), t.colunaUrl(), t.colunaOrdem()), String.class, (Object) dono);

        jdbcTemplate.update("DELETE FROM %s WHERE %s = ?".formatted(t.tabela(), t.colunaDono()), (Object) dono);

        String insercao = "INSERT INTO %s (%s, %s, %s) VALUES (?, ?, ?)"
                .formatted(t.tabela(), t.colunaDono(), t.colunaUrl(), t.colunaOrdem());
        for (int posicao = 0; posicao < urls.size(); posicao++) {
            jdbcTemplate.update(insercao, dono, urls.get(posicao), posicao);
        }
    }
}
