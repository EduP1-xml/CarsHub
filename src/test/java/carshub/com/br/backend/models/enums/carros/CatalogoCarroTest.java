package carshub.com.br.backend.models.enums.carros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regras do catalogo (listas Marca, Modelo e Cor): cada modelo tem marca, as
 * constantes cabem nas colunas do banco e os textos exibidos seguem o padrao.
 */
class CatalogoCarroTest {

    @Test
    @DisplayName("todo modelo da lista tem marca e leva o prefixo dela; so o OUTRO vale para qualquer marca")
    void modelosTemMarca() {
        for (Modelo modelo : Modelo.values()) {
            if (modelo == Modelo.OUTRO) {
                assertThat(modelo.getMarca()).isNull();
                continue;
            }
            assertThat(modelo.getMarca()).as(modelo.name()).isNotNull().isNotEqualTo(Marca.OUTRA);
            assertThat(modelo.name()).startsWith(modelo.getMarca().name() + "_");
        }
    }

    @Test
    @DisplayName("toda marca da lista tem modelos; OUTRA so aceita o modelo OUTRO")
    void marcasTemModelos() {
        for (Marca marca : Marca.values()) {
            if (marca == Marca.OUTRA) {
                assertThat(marca.modelos()).isEmpty();
            } else {
                assertThat(marca.modelos()).as(marca.name()).isNotEmpty();
            }
        }
        assertThat(Modelo.OUTRO.pertenceA(Marca.OUTRA)).isTrue();
        assertThat(Modelo.OUTRO.pertenceA(Marca.FIAT)).isTrue();
        assertThat(Modelo.VOLKSWAGEN_GOL.pertenceA(Marca.VOLKSWAGEN)).isTrue();
        assertThat(Modelo.VOLKSWAGEN_GOL.pertenceA(Marca.FIAT)).isFalse();
        assertThat(Modelo.VOLKSWAGEN_GOL.pertenceA(Marca.OUTRA)).isFalse();
    }

    @Test
    @DisplayName("constantes cabem nas colunas: marca e modelo ate 30 caracteres, cor ate 20")
    void constantesCabemNasColunas() {
        assertThat(Arrays.stream(Marca.values()).map(Enum::name)).allMatch(nome -> nome.length() <= 30);
        assertThat(Arrays.stream(Modelo.values()).map(Enum::name)).allMatch(nome -> nome.length() <= 30);
        assertThat(Arrays.stream(Cor.values()).map(Enum::name)).allMatch(nome -> nome.length() <= 20);
    }

    @Test
    @DisplayName("rotulos nao se repetem: marcas entre si, cores entre si e modelos dentro da mesma marca")
    void rotulosUnicos() {
        assertThat(Arrays.stream(Marca.values()).map(marca -> chave(marca.getRotulo()))).doesNotHaveDuplicates();
        assertThat(Arrays.stream(Cor.values()).map(cor -> chave(cor.getRotulo()))).doesNotHaveDuplicates();
        for (Marca marca : Marca.values()) {
            Set<String> vistos = new HashSet<>();
            for (Modelo modelo : marca.modelos()) {
                assertThat(vistos.add(chave(modelo.getRotulo()))).as(modelo.name()).isTrue();
            }
        }
    }

    @Test
    @DisplayName("descreverCarro: marca + modelo; OUTRO e OUTRA viram texto legivel")
    void descreverCarro() {
        assertThat(Modelo.descreverCarro(Marca.VOLKSWAGEN, Modelo.VOLKSWAGEN_GOL)).isEqualTo("Volkswagen Gol");
        assertThat(Modelo.descreverCarro(Marca.MERCEDES_BENZ, Modelo.MERCEDES_BENZ_CLASSE_C))
                .isEqualTo("Mercedes-Benz Classe C");
        assertThat(Modelo.descreverCarro(Marca.FIAT, Modelo.OUTRO)).isEqualTo("Fiat (outro modelo)");
        assertThat(Modelo.descreverCarro(Marca.OUTRA, Modelo.OUTRO)).isEqualTo("Carro de outra marca");
        assertThat(Modelo.descreverCarro(null, Modelo.OUTRO)).isEqualTo("Carro");
    }

    @Test
    @DisplayName("as opcoes 'outra/outro' ficam por ultimo na lista")
    void outrosPorUltimo() {
        assertThat(Marca.values()[Marca.values().length - 1]).isEqualTo(Marca.OUTRA);
        assertThat(Modelo.values()[Modelo.values().length - 1]).isEqualTo(Modelo.OUTRO);
        assertThat(Cor.values()[Cor.values().length - 1]).isEqualTo(Cor.OUTRA);
    }

    private static String chave(String rotulo) {
        return Normalizer.normalize(rotulo, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
