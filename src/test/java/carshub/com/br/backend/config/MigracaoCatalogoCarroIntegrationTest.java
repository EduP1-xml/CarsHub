package carshub.com.br.backend.config;

import carshub.com.br.backend.models.entities.Carro;
import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.models.entities.FiltroCarro;
import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;
import carshub.com.br.backend.repositories.FiltroCarroRepository;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarCarro;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rotina de subida do catalogo contra o MySQL real: valores antigos (texto
 * digitado) de carros e filtros viram constantes. Os dados PERMANECEM no banco.
 */
class MigracaoCatalogoCarroIntegrationTest extends TesteIntegracaoBase {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MigracaoCatalogoCarro migracao;

    @Autowired
    private FiltroCarroRepository repositorioFiltro;

    private static byte[] bytes(UUID id) {
        return ByteBuffer.allocate(16).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).array();
    }

    @Test
    @DisplayName("carro com marca/modelo/cor digitados vira constantes; o que ja e constante nao muda")
    void converteCarro() {
        Entusiasta dono = criarColecionador(repositorioEntusiasta, emailUnico("mig" + sufixoUnico()), cpfUnico());
        Carro antigo = criarCarro(repositorioCarro, dono.getColecionador(), placaUnico());
        Carro atual = criarCarro(repositorioCarro, dono.getColecionador(), placaUnico());
        jdbcTemplate.update("UPDATE Carro SET marca_Carro = ?, modelo_Carro = ?, cor_Carro = ? WHERE id_Carro = ?",
                "Volks", "gol g5", "prata", bytes(antigo.getId()));

        migracao.run(null);

        Map<String, Object> linha = jdbcTemplate.queryForMap(
                "SELECT marca_Carro, modelo_Carro, cor_Carro FROM Carro WHERE id_Carro = ?", (Object) bytes(antigo.getId()));
        assertThat(linha.get("marca_Carro")).isEqualTo("VOLKSWAGEN");
        assertThat(linha.get("modelo_Carro")).isEqualTo("VOLKSWAGEN_GOL");
        assertThat(linha.get("cor_Carro")).isEqualTo("PRATA");

        Carro relido = repositorioCarro.findById(atual.getId()).orElseThrow();
        assertThat(relido.getMarca()).isEqualTo(Marca.VOLKSWAGEN);
        assertThat(relido.getModelo()).isEqualTo(Modelo.VOLKSWAGEN_GOL);
        assertThat(relido.getCor()).isEqualTo(Cor.PRATA);
    }

    @Test
    @DisplayName("filtro com textos antigos vira constantes (sem repetir valores); modelo usa a marca do filtro")
    void converteFiltro() {
        FiltroCarro filtro = new FiltroCarro();
        filtro.getMarcas().add(Marca.RAM);
        filtro.getModelos().add(Modelo.RAM_1500);
        filtro.getCores().add(Cor.AZUL);
        filtro = repositorioFiltro.saveAndFlush(filtro);
        byte[] id = bytes(filtro.getId());

        jdbcTemplate.update("UPDATE FiltroCarro_Marcas SET marca = 'ram' WHERE idFiltroCarro = ?", (Object) id);
        jdbcTemplate.update("UPDATE FiltroCarro_Modelos SET modelo = 'Classic' WHERE idFiltroCarro = ?", (Object) id);
        jdbcTemplate.update("INSERT INTO FiltroCarro_Modelos (idFiltroCarro, modelo) VALUES (?, 'classic 2500')", (Object) id);
        jdbcTemplate.update("UPDATE FiltroCarro_Cores SET cor = 'Azul marinho' WHERE idFiltroCarro = ?", (Object) id);
        jdbcTemplate.update("INSERT INTO FiltroCarro_Cores (idFiltroCarro, cor) VALUES (?, 'Furta-cor')", (Object) id);

        migracao.run(null);

        assertThat(valores("SELECT marca FROM FiltroCarro_Marcas WHERE idFiltroCarro = ?", id)).containsExactly("RAM");
        assertThat(valores("SELECT modelo FROM FiltroCarro_Modelos WHERE idFiltroCarro = ?", id))
                .containsExactly("RAM_CLASSIC");
        assertThat(valores("SELECT cor FROM FiltroCarro_Cores WHERE idFiltroCarro = ?", id))
                .containsExactlyInAnyOrder("AZUL", "OUTRA");
    }

    private List<String> valores(String sql, byte[] id) {
        return jdbcTemplate.queryForList(sql, String.class, (Object) id);
    }
}
