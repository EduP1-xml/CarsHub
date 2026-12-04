package carshub.com.br.backend.controllers;

import carshub.com.br.backend.config.MigracaoUrlFotos;
import carshub.com.br.backend.models.entities.Carro;
import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.tasks.FotosNulasTask;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarCarro;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FOTOS — base da funcionalidade: limites de tamanho (413), normalizacao da
 * ordem/URLs nulas, exclusao dos arquivos no storage e erros da foto de perfil.
 *
 * Os limites de tamanho do profile de teste sao REDUZIDOS (application-test.yaml:
 * soma das fotos 2MB, dados 64KB) para nao montar 100MB em memoria.
 */
class FotosBaseIntegrationTest extends TesteIntegracaoBase {

    private static final String CARROS = "/api/carshub/colecionador/carros";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FotosNulasTask fotosNulasTask;

    @Autowired
    private MigracaoUrlFotos migracaoUrlFotos;

    @Value("${app.upload.dir}")
    private String diretorioUpload;

    private String corpoCarro(String placa) {
        return """
                {"marca":"Volkswagen","modelo":"Gol","carroceria":"HATCH","ano":2015,"cor":"Prata",
                 "quantidadeCilindros":4,"motor":"LINHA","litragemMotor":1.6,"injecao":"ELETRONICA",
                 "alimentacao":"ASPIRADO","combustivel":"FLEX","cambio":"MANUAL","tracao":"DIANTEIRA",
                 "suspensao":"FIXA","freio":"DISCO","direcao":"HIDRAULICA","roda":"LIGA_LEVE","aro":15,
                 "numeroPortas":4,"numeroAssentos":5,"materialRevestimentoInterno":"TECIDO","placa":"%s",
                 "vidrosEletricos":true,"som":true,"arCondicionado":true,"tetoSolar":false}
                """.formatted(placa).replace("\n", "");
    }

    private Entusiasta novoColecionador(String marcador) {
        return criarColecionador(repositorioEntusiasta, emailUnico(marcador + sufixoUnico()), cpfUnico());
    }

    private static MockMultipartFile dados(String json) {
        return new MockMultipartFile("dados", "", "application/json", json.getBytes());
    }

    private static MockMultipartFile foto(String nome, int bytes) {
        return new MockMultipartFile("arquivos", nome, "image/png", new byte[bytes]);
    }

    private Path arquivoLocalDaUrl(String url) {
        String caminho = URI.create(url).getPath().substring("/uploads/".length());
        return Paths.get(diretorioUpload).toAbsolutePath().normalize().resolve(caminho);
    }

    private static byte[] bytesDoUuid(UUID id) {
        return ByteBuffer.allocate(16).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).array();
    }

    // ------------------------------------------------------------------
    // Limites de tamanho (413)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("soma das fotos acima do limite por envio -> 413 com mensagem das fotos")
    void somaDasFotosAcimaDoLimite413() throws Exception {
        Entusiasta entusiasta = novoColecionador("soma");
        int umMegaEMeio = 1_500_000;

        mockMvc.perform(multipart(CARROS).file(dados(corpoCarro(placaUnico())))
                        .file(foto("a.png", umMegaEMeio)).file(foto("b.png", umMegaEMeio))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().is(413))
                .andExpect(content().string(containsString("conjunto de fotos")));
        // Barrado antes do controller: nenhum arquivo chega ao storage.
        assertThat(arquivosNoStorage("colecionador", entusiasta.getId())).isZero();
    }

    @Test
    @DisplayName("fotos somando abaixo do limite + dados normais -> aceito (os dados nao consomem a cota)")
    void fotosAbaixoDoLimiteAceitas() throws Exception {
        Entusiasta entusiasta = novoColecionador("abaixo");
        int quaseUmMega = 990_000;

        mockMvc.perform(multipart(CARROS).file(dados(corpoCarro(placaUnico())))
                        .file(foto("a.png", quaseUmMega)).file(foto("b.png", quaseUmMega))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("parte \"dados\" acima do teto -> 413 com mensagem generica")
    void dadosDoMultipartAcimaDoLimite413() throws Exception {
        Entusiasta entusiasta = novoColecionador("dados");
        String corpoGigante = corpoCarro(placaUnico()).replace("\"cor\":\"Prata\"",
                "\"cor\":\"Prata\",\"lixo\":\"" + "x".repeat(70_000) + "\"");

        mockMvc.perform(multipart(CARROS).file(dados(corpoGigante))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().is(413))
                .andExpect(content().string("A requisição excede o tamanho permitido."));
    }

    @Test
    @DisplayName("JSON comum acima do teto -> 413; JSON de tamanho normal segue sem impacto")
    void jsonComumAcimaDoLimite413() throws Exception {
        Entusiasta entusiasta = novoColecionador("json");

        String gigante = "{\"nome\":\"" + "x".repeat(70_000) + "\"}";
        mockMvc.perform(patch("/api/carshub/entusiastas/perfil").contentType(MediaType.APPLICATION_JSON)
                        .content(gigante).with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().is(413))
                .andExpect(content().string("A requisição excede o tamanho permitido."));

        mockMvc.perform(put("/api/carshub/entusiastas/localizacao").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"latitude\":-23.55,\"longitude\":-46.63}")
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isNoContent());
    }

    // ------------------------------------------------------------------
    // Normalizacao: URLs nulas + ordem 0..n-1 (task de hora em hora)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("task horaria apaga URL nula e renumera a ordem mantendo a sequencia original")
    void taskRemoveNulasERenumera() {
        Entusiasta entusiasta = novoColecionador("nulas");
        Carro carro = criarCarro(repositorioCarro, entusiasta.getColecionador(), placaUnico());
        byte[] id = bytesDoUuid(carro.getId());

        String insercao = "INSERT INTO FotosCarro_Carro (idCarro_Carro, fotosCarro_Carro, ordemFoto_Carro) VALUES (?, ?, ?)";
        jdbcTemplate.update(insercao, id, "http://localhost/uploads/x/segunda.png", 7);
        jdbcTemplate.update(insercao, id, null, 3);
        jdbcTemplate.update(insercao, id, "http://localhost/uploads/x/primeira.png", 1);

        fotosNulasTask.removerFotosNulas();

        List<String> urls = jdbcTemplate.queryForList(
                "SELECT fotosCarro_Carro FROM FotosCarro_Carro WHERE idCarro_Carro = ? ORDER BY ordemFoto_Carro",
                String.class, (Object) id);
        List<Integer> ordens = jdbcTemplate.queryForList(
                "SELECT ordemFoto_Carro FROM FotosCarro_Carro WHERE idCarro_Carro = ? ORDER BY ordemFoto_Carro",
                Integer.class, (Object) id);

        assertThat(urls).containsExactly("http://localhost/uploads/x/primeira.png", "http://localhost/uploads/x/segunda.png");
        assertThat(ordens).containsExactly(0, 1);
    }

    @Test
    @DisplayName("migracao reescreve URL antiga do bucket para a base atual e nao toca as demais")
    void migracaoReescreveUrlsAntigas() {
        Entusiasta entusiasta = novoColecionador("migurl");
        Carro carro = criarCarro(repositorioCarro, entusiasta.getColecionador(), placaUnico());
        byte[] id = bytesDoUuid(carro.getId());

        String insercao = "INSERT INTO FotosCarro_Carro (idCarro_Carro, fotosCarro_Carro, ordemFoto_Carro) VALUES (?, ?, ?)";
        jdbcTemplate.update(insercao, id, "http://localhost:9000/carshub-uploads/uploads/colecionador/a.jpg", 0);
        jdbcTemplate.update(insercao, id, "/carshub-uploads/uploads/colecionador/b.jpg", 1);
        jdbcTemplate.update(insercao, id, "https://externo.com/foto.jpg", 2);
        jdbcTemplate.update("UPDATE Usuario SET urlFotoPerfil_Usuario = ? WHERE id_Usuario = ?",
                "http://192.168.0.5:9000/carshub-uploads/uploads/colecionador/perfil.png", bytesDoUuid(entusiasta.getId()));

        String marcador = "/carshub-uploads/uploads/";
        migracaoUrlFotos.reescrever(marcador, marcador);
        int segundaRodada = migracaoUrlFotos.reescrever(marcador, marcador);

        List<String> urls = jdbcTemplate.queryForList(
                "SELECT fotosCarro_Carro FROM FotosCarro_Carro WHERE idCarro_Carro = ? ORDER BY ordemFoto_Carro",
                String.class, (Object) id);
        assertThat(urls).containsExactly(
                "/carshub-uploads/uploads/colecionador/a.jpg",
                "/carshub-uploads/uploads/colecionador/b.jpg",
                "https://externo.com/foto.jpg");
        assertThat(jdbcTemplate.queryForObject("SELECT urlFotoPerfil_Usuario FROM Usuario WHERE id_Usuario = ?",
                String.class, (Object) bytesDoUuid(entusiasta.getId())))
                .isEqualTo("/carshub-uploads/uploads/colecionador/perfil.png");
        assertThat(segundaRodada).isZero();
    }

    // ------------------------------------------------------------------
    // Arquivos orfaos: exclusao no storage
    // ------------------------------------------------------------------

    @Test
    @DisplayName("excluir o carro apaga os arquivos das fotos do storage")
    void excluirCarroApagaArquivos() throws Exception {
        Entusiasta entusiasta = novoColecionador("excl");

        MvcResult criado = mockMvc.perform(multipart(CARROS).file(dados(corpoCarro(placaUnico())))
                        .file(foto("capa.png", 10))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated())
                .andReturn();
        var json = objectMapper.readTree(criado.getResponse().getContentAsString());
        String url = json.get("fotosCarro").get(0).asText();
        Path arquivo = arquivoLocalDaUrl(url);
        assertThat(Files.exists(arquivo)).isTrue();

        mockMvc.perform(delete(CARROS + "/{id}", json.get("idCarro").asText())
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isNoContent());

        assertThat(Files.exists(arquivo)).isFalse();
    }

    // ------------------------------------------------------------------
    // Foto de perfil: 1 foto, erros pelo GlobalException
    // ------------------------------------------------------------------

    @Test
    @DisplayName("foto de perfil em formato invalido -> 415 (antes virava 500)")
    void fotoPerfilFormatoInvalido415() throws Exception {
        Entusiasta entusiasta = novoColecionador("gif");

        mockMvc.perform(multipart("/api/carshub/entusiastas/foto-perfil")
                        .file(new MockMultipartFile("arquivo", "avatar.gif", "image/gif", new byte[]{1}))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("trocar a foto de perfil apaga a anterior do storage (continua sendo 1 foto)")
    void trocarFotoPerfilApagaAnterior() throws Exception {
        Entusiasta entusiasta = novoColecionador("perfil");

        String primeira = mockMvc.perform(multipart("/api/carshub/entusiastas/foto-perfil")
                        .file(new MockMultipartFile("arquivo", "um.png", "image/png", new byte[]{1}))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertThat(Files.exists(arquivoLocalDaUrl(primeira))).isTrue();

        String segunda = mockMvc.perform(multipart("/api/carshub/entusiastas/foto-perfil")
                        .file(new MockMultipartFile("arquivo", "dois.png", "image/png", new byte[]{2}))
                        .with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertThat(Files.exists(arquivoLocalDaUrl(primeira))).isFalse();
        assertThat(Files.exists(arquivoLocalDaUrl(segunda))).isTrue();
        assertThat(repositorioUsuario.findById(entusiasta.getId()).orElseThrow().getUrlFotoPerfil()).isEqualTo(segunda);
    }
}
