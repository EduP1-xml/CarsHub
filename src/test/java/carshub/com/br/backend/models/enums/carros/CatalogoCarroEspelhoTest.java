package carshub.com.br.backend.models.enums.carros;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * O frontend espelha Marca, Modelo e Cor em Frontend/src/utils/catalogoCarro.ts
 * (mesmas constantes, mesma ordem, mesmos rotulos e a marca de cada modelo).
 * Este teste le o arquivo do frontend e falha se os dois lados divergirem.
 * Fora do repositorio completo (sem a pasta Frontend), o teste e ignorado.
 */
class CatalogoCarroEspelhoTest {

    private static final Path ESPELHO = Path.of("Frontend", "src", "utils", "catalogoCarro.ts");

    private static final Pattern ROTULO = Pattern.compile("^ {2}([A-Z0-9_]+): '([^']*)',$");
    private static final Pattern MODELO =
            Pattern.compile("^ {2}([A-Z0-9_]+): \\{ rotulo: '([^']*)', marca: (?:'([A-Z0-9_]+)'|null) },$");

    private static List<String> linhas;

    @BeforeAll
    static void lerEspelho() throws IOException {
        assumeTrue(Files.exists(ESPELHO), "Frontend ausente: espelho nao conferido");
        linhas = Files.readAllLines(ESPELHO, StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("marcas: mesmas constantes, ordem e rotulos")
    void marcas() {
        List<String> esperado = Arrays.stream(Marca.values()).map(m -> m.name() + "=" + m.getRotulo()).toList();
        assertThat(rotulosDoBloco("export const LABEL_MARCA")).containsExactlyElementsOf(esperado);
    }

    @Test
    @DisplayName("cores: mesmas constantes, ordem e rotulos")
    void cores() {
        List<String> esperado = Arrays.stream(Cor.values()).map(c -> c.name() + "=" + c.getRotulo()).toList();
        assertThat(rotulosDoBloco("export const LABEL_COR")).containsExactlyElementsOf(esperado);
    }

    @Test
    @DisplayName("modelos: mesmas constantes, ordem, rotulos e marca de cada um")
    void modelos() {
        List<String> esperado = Arrays.stream(Modelo.values())
                .map(m -> m.name() + "=" + m.getRotulo() + "@" + (m.getMarca() == null ? "null" : m.getMarca().name()))
                .toList();

        List<String> doFrontend = new ArrayList<>();
        for (String linha : bloco("export const MODELOS")) {
            Matcher m = MODELO.matcher(linha);
            if (m.matches()) {
                doFrontend.add(m.group(1) + "=" + m.group(2) + "@" + (m.group(3) == null ? "null" : m.group(3)));
            }
        }
        assertThat(doFrontend).containsExactlyElementsOf(esperado);
    }

    private static List<String> rotulosDoBloco(String inicio) {
        List<String> encontrados = new ArrayList<>();
        for (String linha : bloco(inicio)) {
            Matcher m = ROTULO.matcher(linha);
            if (m.matches()) {
                encontrados.add(m.group(1) + "=" + m.group(2));
            }
        }
        return encontrados;
    }

    /** Linhas entre "inicio ... {" e o "}" que fecha o objeto (primeira linha que comeca com "}"). */
    private static List<String> bloco(String inicio) {
        int primeira = -1;
        for (int i = 0; i < linhas.size(); i++) {
            if (linhas.get(i).startsWith(inicio)) {
                primeira = i + 1;
                break;
            }
        }
        assertThat(primeira).as("bloco '%s' no espelho", inicio).isPositive();
        List<String> bloco = new ArrayList<>();
        for (int i = primeira; i < linhas.size() && !linhas.get(i).startsWith("}"); i++) {
            bloco.add(linhas.get(i));
        }
        return bloco;
    }
}
