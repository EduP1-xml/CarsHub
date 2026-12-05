package carshub.com.br.backend.config;

import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Marca, modelo e cor do carro deixaram de ser texto livre e passaram a ser as
 * listas Marca, Modelo e Cor. Sem conversao, o Hibernate nao conseguiria ler
 * os valores antigos ("Volkswagen" nao e uma constante) e a garagem quebraria.
 *
 * Na subida, esta rotina converte os valores antigos (texto digitado) para as
 * constantes, nos carros e nos filtros de clube/evento: "Volkswagen" ->
 * VOLKSWAGEN, "gol g5" -> VOLKSWAGEN_GOL, "prata" -> PRATA. O que nao for
 * reconhecido vira OUTRA (marca), OUTRO (modelo) ou OUTRA (cor) — o dono pode
 * corrigir depois editando o carro ou o filtro.
 *
 * Idempotente: com tudo convertido, so le. Pode sair do codigo quando todos os
 * bancos em uso ja tiverem subido com esta versao.
 */
@Component
@Slf4j
public class MigracaoCatalogoCarro implements ApplicationRunner {

    /** Apelidos comuns de marca (ja normalizados) alem dos rotulos. */
    private static final Map<String, Marca> APELIDOS_MARCA = Map.ofEntries(
            Map.entry("vw", Marca.VOLKSWAGEN),
            Map.entry("volks", Marca.VOLKSWAGEN),
            Map.entry("gm", Marca.CHEVROLET),
            Map.entry("chevy", Marca.CHEVROLET),
            Map.entry("mercedes", Marca.MERCEDES_BENZ),
            Map.entry("chery", Marca.CAOA_CHERY),
            Map.entry("alfa", Marca.ALFA_ROMEO),
            Map.entry("aston", Marca.ASTON_MARTIN),
            Map.entry("rangerover", Marca.LAND_ROVER),
            Map.entry("greatwall", Marca.GWM),
            Map.entry("haval", Marca.GWM),
            Map.entry("dkw", Marca.DKW_VEMAG),
            Map.entry("vemag", Marca.DKW_VEMAG),
            Map.entry("rolls", Marca.ROLLS_ROYCE));

    /** Formas comuns de cor (ja normalizadas) alem dos rotulos. */
    private static final Map<String, Cor> APELIDOS_COR = Map.ofEntries(
            Map.entry("branca", Cor.BRANCO),
            Map.entry("preta", Cor.PRETO),
            Map.entry("vermelha", Cor.VERMELHO),
            Map.entry("amarela", Cor.AMARELO),
            Map.entry("dourada", Cor.DOURADO),
            Map.entry("roxa", Cor.ROXO),
            Map.entry("prateado", Cor.PRATA),
            Map.entry("prateada", Cor.PRATA),
            Map.entry("marron", Cor.MARROM),
            Map.entry("bordo", Cor.VINHO));

    private static final Map<String, Marca> CHAVES_MARCA = chaves(Arrays.asList(Marca.values()), Marca::getRotulo,
            APELIDOS_MARCA);
    private static final Map<String, Cor> CHAVES_COR = chaves(Arrays.asList(Cor.values()), Cor::getRotulo,
            APELIDOS_COR);

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transacao;

    public MigracaoCatalogoCarro(JdbcTemplate jdbcTemplate, PlatformTransactionManager gerenciadorTransacao) {
        this.jdbcTemplate = jdbcTemplate;
        this.transacao = new TransactionTemplate(gerenciadorTransacao);
    }

    @Override
    public void run(ApplicationArguments args) {
        int[] convertidos = transacao.execute(status -> new int[]{converterCarros(), converterFiltros()});
        if (convertidos != null && (convertidos[0] > 0 || convertidos[1] > 0)) {
            log.info("Catálogo de carros: {} carro(s) e {} filtro(s) convertidos para as listas de marca, modelo e cor.",
                    convertidos[0], convertidos[1]);
        }
    }

    // ==================================================================
    // CONVERSAO DOS VALORES ANTIGOS
    // ==================================================================

    private int converterCarros() {
        int convertidos = 0;
        List<Map<String, Object>> carros = jdbcTemplate.queryForList(
                "SELECT id_Carro AS id, marca_Carro AS marca, modelo_Carro AS modelo, cor_Carro AS cor FROM Carro");
        for (Map<String, Object> carro : carros) {
            String marcaAtual = (String) carro.get("marca");
            String modeloAtual = (String) carro.get("modelo");
            String corAtual = (String) carro.get("cor");

            Marca marca = resolverMarca(marcaAtual);
            Modelo modelo = resolverModelo(marca, modeloAtual);
            Cor cor = resolverCor(corAtual);

            if (!marca.name().equals(marcaAtual) || !modelo.name().equals(modeloAtual) || !cor.name().equals(corAtual)) {
                jdbcTemplate.update("UPDATE Carro SET marca_Carro = ?, modelo_Carro = ?, cor_Carro = ? WHERE id_Carro = ?",
                        marca.name(), modelo.name(), cor.name(), carro.get("id"));
                convertidos++;
            }
        }
        return convertidos;
    }

    /** Devolve quantos filtros tiveram algum valor convertido. */
    private int converterFiltros() {
        Set<String> alterados = new HashSet<>();
        converterTabela("FiltroCarro_Marcas", "marca", (filtro, texto) -> resolverMarca(texto).name(), alterados);

        // Com as marcas ja convertidas, elas desempatam os modelos de mesmo nome em marcas diferentes.
        Map<String, Set<Marca>> marcasPorFiltro = new HashMap<>();
        for (Map<String, Object> linha : jdbcTemplate.queryForList(
                "SELECT idFiltroCarro AS id, marca AS valor FROM FiltroCarro_Marcas")) {
            marcasPorFiltro.computeIfAbsent(HexFormat.of().formatHex((byte[]) linha.get("id")),
                    chave -> EnumSet.noneOf(Marca.class)).add(Marca.valueOf((String) linha.get("valor")));
        }
        converterTabela("FiltroCarro_Modelos", "modelo",
                (filtro, texto) -> resolverModeloDoFiltro(marcasPorFiltro.getOrDefault(filtro, Set.of()), texto).name(),
                alterados);
        converterTabela("FiltroCarro_Cores", "cor", (filtro, texto) -> resolverCor(texto).name(), alterados);
        return alterados.size();
    }

    /**
     * Reescreve os valores de cada filtro que tiver algum valor fora da lista.
     * Apaga e insere de novo: dois textos podem virar a mesma constante, e a
     * chave da tabela e (filtro, valor).
     */
    private void converterTabela(String tabela, String coluna, BiFunction<String, String, String> conversor,
                                 Set<String> alterados) {
        Map<String, byte[]> idPorChave = new HashMap<>();
        Map<String, List<String>> valoresPorFiltro = new LinkedHashMap<>();
        for (Map<String, Object> linha : jdbcTemplate.queryForList(
                "SELECT idFiltroCarro AS id, " + coluna + " AS valor FROM " + tabela)) {
            byte[] id = (byte[]) linha.get("id");
            String chave = HexFormat.of().formatHex(id);
            idPorChave.put(chave, id);
            valoresPorFiltro.computeIfAbsent(chave, k -> new ArrayList<>()).add((String) linha.get("valor"));
        }

        valoresPorFiltro.forEach((chave, valores) -> {
            Set<String> convertidos = new LinkedHashSet<>();
            valores.forEach(valor -> convertidos.add(conversor.apply(chave, valor)));
            if (!new HashSet<>(valores).equals(convertidos)) {
                byte[] id = idPorChave.get(chave);
                jdbcTemplate.update("DELETE FROM " + tabela + " WHERE idFiltroCarro = ?", (Object) id);
                for (String valor : convertidos) {
                    jdbcTemplate.update("INSERT INTO " + tabela + " (idFiltroCarro, " + coluna + ") VALUES (?, ?)",
                            id, valor);
                }
                alterados.add(chave);
            }
        });
    }

    // ==================================================================
    // RESOLUCAO TEXTO -> CONSTANTE (funcoes puras, testadas em MigracaoCatalogoCarroTest)
    // ==================================================================

    /** Constante pelo nome; senao rotulo/apelido igual; senao o rotulo mais longo que inicia o texto; senao OUTRA. */
    static Marca resolverMarca(String texto) {
        if (texto == null) {
            return Marca.OUTRA;
        }
        return porNome(Marca.values(), texto)
                .or(() -> porChave(CHAVES_MARCA, normalizar(texto)))
                .orElse(Marca.OUTRA);
    }

    /** Modelo da marca: constante pelo nome (se for da marca); senao pelo rotulo; senao OUTRO. */
    static Modelo resolverModelo(Marca marca, String texto) {
        if (texto == null) {
            return Modelo.OUTRO;
        }
        Optional<Modelo> pelaConstante = porNome(Modelo.values(), texto).filter(modelo -> modelo.pertenceA(marca));
        if (pelaConstante.isPresent()) {
            return pelaConstante.get();
        }
        return porChave(chaves(marca.modelos(), Modelo::getRotulo, Map.of()), normalizar(texto)).orElse(Modelo.OUTRO);
    }

    /** Modelo do filtro (sem marca propria): primeiro entre as marcas do filtro, depois em todas. */
    static Modelo resolverModeloDoFiltro(Set<Marca> marcasDoFiltro, String texto) {
        if (texto == null) {
            return Modelo.OUTRO;
        }
        Optional<Modelo> pelaConstante = porNome(Modelo.values(), texto);
        if (pelaConstante.isPresent()) {
            return pelaConstante.get();
        }
        String chave = normalizar(texto);
        List<Modelo> daLista = Arrays.stream(Modelo.values()).filter(modelo -> modelo != Modelo.OUTRO).toList();
        List<Modelo> dasMarcas = daLista.stream().filter(modelo -> marcasDoFiltro.contains(modelo.getMarca())).toList();
        return porChave(chaves(dasMarcas, Modelo::getRotulo, Map.of()), chave)
                .or(() -> porChave(chaves(daLista, Modelo::getRotulo, Map.of()), chave))
                .orElse(Modelo.OUTRO);
    }

    static Cor resolverCor(String texto) {
        if (texto == null) {
            return Cor.OUTRA;
        }
        return porNome(Cor.values(), texto)
                .or(() -> porChave(CHAVES_COR, normalizar(texto)))
                .orElse(Cor.OUTRA);
    }

    private static <E extends Enum<E>> Optional<E> porNome(E[] constantes, String texto) {
        String nome = texto.trim();
        return Arrays.stream(constantes).filter(constante -> constante.name().equals(nome)).findFirst();
    }

    /** Chave igual; senao a chave mais longa que inicia o texto ("golg5" -> "gol"; "golfgti" -> "golf"). */
    private static <E> Optional<E> porChave(Map<String, E> chaves, String chave) {
        if (chave.isEmpty()) {
            return Optional.empty();
        }
        E igual = chaves.get(chave);
        if (igual != null) {
            return Optional.of(igual);
        }
        // Prefixo só com nomes de 2+ caracteres: "X" (Neta, Zeekr) ou "5" (Jaecoo)
        // casariam com qualquer texto que comece com essa letra ou dígito.
        return chaves.entrySet().stream()
                .filter(entrada -> entrada.getKey().length() >= 2 && chave.startsWith(entrada.getKey()))
                .max(Comparator.comparingInt(entrada -> entrada.getKey().length()))
                .map(Map.Entry::getValue);
    }

    /** Rotulo normalizado -> constante (o primeiro vence em rotulos iguais), mais os apelidos. */
    private static <E> Map<String, E> chaves(Collection<E> constantes, Function<E, String> rotulo,
                                             Map<String, E> apelidos) {
        Map<String, E> chaves = new LinkedHashMap<>();
        for (E constante : constantes) {
            String chave = normalizar(rotulo.apply(constante));
            if (!chave.isEmpty()) {
                chaves.putIfAbsent(chave, constante);
            }
        }
        apelidos.forEach(chaves::putIfAbsent);
        return chaves;
    }

    /** Sem acento, minusculo, so letras e numeros: "Citroën C4" -> "citroenc4", "GT-R" -> "gtr". */
    static String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
