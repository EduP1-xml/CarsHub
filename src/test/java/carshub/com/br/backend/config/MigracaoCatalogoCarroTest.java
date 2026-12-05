package carshub.com.br.backend.config;

import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Conversao dos textos antigos (digitados) para as constantes do catalogo — funcoes puras. */
class MigracaoCatalogoCarroTest {

    @Test
    @DisplayName("marca: constante, rotulo sem acento/maiuscula, apelido e prefixo; o resto vira OUTRA")
    void marca() {
        assertThat(MigracaoCatalogoCarro.resolverMarca("NISSAN")).isEqualTo(Marca.NISSAN);
        assertThat(MigracaoCatalogoCarro.resolverMarca(" Volkswagen ")).isEqualTo(Marca.VOLKSWAGEN);
        assertThat(MigracaoCatalogoCarro.resolverMarca("citroen")).isEqualTo(Marca.CITROEN);
        assertThat(MigracaoCatalogoCarro.resolverMarca("Mercedes Benz")).isEqualTo(Marca.MERCEDES_BENZ);
        assertThat(MigracaoCatalogoCarro.resolverMarca("VW")).isEqualTo(Marca.VOLKSWAGEN);
        assertThat(MigracaoCatalogoCarro.resolverMarca("Mercedes")).isEqualTo(Marca.MERCEDES_BENZ);
        assertThat(MigracaoCatalogoCarro.resolverMarca("Chevrolet do Brasil")).isEqualTo(Marca.CHEVROLET);
        assertThat(MigracaoCatalogoCarro.resolverMarca("Marca Inexistente")).isEqualTo(Marca.OUTRA);
        assertThat(MigracaoCatalogoCarro.resolverMarca("")).isEqualTo(Marca.OUTRA);
        assertThat(MigracaoCatalogoCarro.resolverMarca(null)).isEqualTo(Marca.OUTRA);
    }

    @Test
    @DisplayName("modelo do carro: so entre os modelos da marca; o rotulo mais longo que inicia o texto vence")
    void modeloDoCarro() {
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.NISSAN, "GTR")).isEqualTo(Modelo.NISSAN_GT_R);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.VOLKSWAGEN, "gol g5")).isEqualTo(Modelo.VOLKSWAGEN_GOL);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.VOLKSWAGEN, "Golf GTI")).isEqualTo(Modelo.VOLKSWAGEN_GOLF);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.VOLKSWAGEN, "Brasilia")).isEqualTo(Modelo.VOLKSWAGEN_BRASILIA);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.VOLKSWAGEN, "VOLKSWAGEN_FUSCA"))
                .isEqualTo(Modelo.VOLKSWAGEN_FUSCA);
        // Modelo de outra marca ou desconhecido -> OUTRO.
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.VOLKSWAGEN, "Uno")).isEqualTo(Modelo.OUTRO);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.FIAT, "VOLKSWAGEN_FUSCA")).isEqualTo(Modelo.OUTRO);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.OUTRA, "Qualquer")).isEqualTo(Modelo.OUTRO);
        assertThat(MigracaoCatalogoCarro.resolverModelo(Marca.FIAT, null)).isEqualTo(Modelo.OUTRO);
    }

    @Test
    @DisplayName("modelo do filtro: prefere as marcas do filtro; sem elas procura em todas")
    void modeloDoFiltro() {
        assertThat(MigracaoCatalogoCarro.resolverModeloDoFiltro(Set.of(Marca.VOLKSWAGEN), "Fusca"))
                .isEqualTo(Modelo.VOLKSWAGEN_FUSCA);
        assertThat(MigracaoCatalogoCarro.resolverModeloDoFiltro(Set.of(), "uno mille")).isEqualTo(Modelo.FIAT_UNO);
        // "Classic" existe na Chevrolet e na RAM: a marca do filtro desempata.
        assertThat(MigracaoCatalogoCarro.resolverModeloDoFiltro(Set.of(Marca.RAM), "Classic")).isEqualTo(Modelo.RAM_CLASSIC);
        assertThat(MigracaoCatalogoCarro.resolverModeloDoFiltro(Set.of(Marca.CHEVROLET), "Classic"))
                .isEqualTo(Modelo.CHEVROLET_CLASSIC);
        assertThat(MigracaoCatalogoCarro.resolverModeloDoFiltro(Set.of(), "xyz")).isEqualTo(Modelo.OUTRO);
    }

    @Test
    @DisplayName("cor: constante, rotulo, forma feminina e prefixo; o resto vira OUTRA")
    void cor() {
        assertThat(MigracaoCatalogoCarro.resolverCor("VERDE")).isEqualTo(Cor.VERDE);
        assertThat(MigracaoCatalogoCarro.resolverCor("prata")).isEqualTo(Cor.PRATA);
        assertThat(MigracaoCatalogoCarro.resolverCor("Branca")).isEqualTo(Cor.BRANCO);
        assertThat(MigracaoCatalogoCarro.resolverCor("Azul marinho")).isEqualTo(Cor.AZUL);
        assertThat(MigracaoCatalogoCarro.resolverCor("Prata metálico")).isEqualTo(Cor.PRATA);
        assertThat(MigracaoCatalogoCarro.resolverCor("Furta-cor")).isEqualTo(Cor.OUTRA);
        assertThat(MigracaoCatalogoCarro.resolverCor(null)).isEqualTo(Cor.OUTRA);
    }

    @Test
    @DisplayName("normalizar: sem acento, minusculo, so letras e numeros")
    void normalizar() {
        assertThat(MigracaoCatalogoCarro.normalizar("Citroën C4")).isEqualTo("citroenc4");
        assertThat(MigracaoCatalogoCarro.normalizar("GT-R")).isEqualTo("gtr");
        assertThat(MigracaoCatalogoCarro.normalizar("Up!")).isEqualTo("up");
    }
}
