package carshub.com.br.backend.controllers;

import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FOTOS do carro — edicao independente dos dados (PUT .../{idCarro}/fotos):
 * lista FINAL na ordem (URLs atuais + "novo:N"), capa = posicao 0, fotos que
 * saem apagadas do storage, e a capa na listagem da garagem.
 */
class FotosCarroIntegrationTest extends TesteIntegracaoBase {

    private static final String BASE = "/api/carshub/colecionador/carros";

    @Value("${app.upload.dir}")
    private String diretorioUpload;

    private record CarroComFotos(UUID id, List<String> fotos) {
    }

    private String corpoCarro(String placa) {
        return """
                {"marca":"VOLKSWAGEN","modelo":"VOLKSWAGEN_GOL","carroceria":"HATCH","ano":2015,"cor":"PRATA",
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

    private static MockMultipartFile arquivo(String nome) {
        return new MockMultipartFile("arquivos", nome, "image/png", nome.getBytes());
    }

    private static List<String> lista(JsonNode array) {
        List<String> valores = new ArrayList<>();
        array.forEach(no -> valores.add(no.asText()));
        return valores;
    }

    private Path arquivoLocal(String url) {
        String caminho = URI.create(url).getPath().substring("/uploads/".length());
        return Paths.get(diretorioUpload).toAbsolutePath().normalize().resolve(caminho);
    }

    private CarroComFotos criarComFotos(Entusiasta dono, int quantidade) throws Exception {
        MockMultipartHttpServletRequestBuilder requisicao = multipart(BASE)
                .file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placaUnico()).getBytes()));
        for (int i = 1; i <= quantidade; i++) {
            requisicao.file(arquivo("original" + i + ".png"));
        }
        String json = mockMvc.perform(requisicao.with(csrfToken()).header("Authorization", tokenDe(dono)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode corpo = objectMapper.readTree(json);
        return new CarroComFotos(UUID.fromString(corpo.get("idCarro").asText()), lista(corpo.get("fotosCarro")));
    }

    /** PUT .../{id}/fotos com a lista final e os arquivos novos. */
    private ResultActions salvarFotos(Entusiasta dono, UUID idCarro, List<String> fotos, MockMultipartFile... novos)
            throws Exception {
        String dados = objectMapper.writeValueAsString(java.util.Map.of("fotos", fotos));
        MockMultipartHttpServletRequestBuilder requisicao = multipart(HttpMethod.PUT, BASE + "/{id}/fotos", idCarro);
        requisicao.file(new MockMultipartFile("dados", "", "application/json", dados.getBytes()));
        for (MockMultipartFile novo : novos) {
            requisicao.file(novo);
        }
        return mockMvc.perform(requisicao.with(csrfToken()).header("Authorization", tokenDe(dono)));
    }

    private List<String> fotosNoDetalhe(Entusiasta dono, UUID idCarro) throws Exception {
        String json = mockMvc.perform(get(BASE + "/{id}", idCarro).header("Authorization", tokenDe(dono)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return lista(objectMapper.readTree(json).get("fotosCarro"));
    }

    // ------------------------------------------------------------------

    @Test
    @DisplayName("cadastro: a ordem dos arquivos e a ordem das fotos, e a primeira e a capa")
    void cadastroMantemOrdemECapa() throws Exception {
        Entusiasta dono = novoColecionador("ord");
        CarroComFotos carro = criarComFotos(dono, 3);

        assertThat(carro.fotos()).hasSize(3);
        assertThat(carro.fotos().get(0)).contains("original1");
        assertThat(carro.fotos().get(2)).contains("original3");
        mockMvc.perform(get(BASE + "/{id}", carro.id()).header("Authorization", tokenDe(dono)))
                .andExpect(jsonPath("$.fotoCapa").value(carro.fotos().get(0)));
    }

    @Test
    @DisplayName("reordenar sem enviar arquivo troca a capa e a ordem persiste")
    void reordenarSemArquivoTrocaCapa() throws Exception {
        Entusiasta dono = novoColecionador("reo");
        CarroComFotos carro = criarComFotos(dono, 3);
        List<String> f = carro.fotos();
        List<String> novaOrdem = List.of(f.get(2), f.get(0), f.get(1));

        salvarFotos(dono, carro.id(), novaOrdem)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoCapa").value(f.get(2)));

        assertThat(fotosNoDetalhe(dono, carro.id())).containsExactlyElementsOf(novaOrdem);
        f.forEach(url -> assertThat(Files.exists(arquivoLocal(url))).isTrue());
    }

    @Test
    @DisplayName("trocar so a foto da posicao 2 mantem as demais e apaga a antiga do storage")
    void trocarSoUmaPosicao() throws Exception {
        Entusiasta dono = novoColecionador("pos");
        CarroComFotos carro = criarComFotos(dono, 3);
        List<String> f = carro.fotos();

        salvarFotos(dono, carro.id(), List.of(f.get(0), "novo:0", f.get(2)), arquivo("substituta.png"))
                .andExpect(status().isOk());

        List<String> depois = fotosNoDetalhe(dono, carro.id());
        assertThat(depois).hasSize(3);
        assertThat(depois.get(0)).isEqualTo(f.get(0));
        assertThat(depois.get(1)).contains("substituta").isNotEqualTo(f.get(1));
        assertThat(depois.get(2)).isEqualTo(f.get(2));
        assertThat(Files.exists(arquivoLocal(f.get(1)))).isFalse();
        assertThat(Files.exists(arquivoLocal(depois.get(1)))).isTrue();
    }

    @Test
    @DisplayName("remover a foto do meio e misturar URLs atuais com varias fotos novas")
    void removerDoMeioEMisturar() throws Exception {
        Entusiasta dono = novoColecionador("mix");
        CarroComFotos carro = criarComFotos(dono, 3);
        List<String> f = carro.fotos();

        salvarFotos(dono, carro.id(), List.of("novo:1", f.get(0), "novo:0", f.get(2)),
                arquivo("nova-a.png"), arquivo("nova-b.png"))
                .andExpect(status().isOk());

        List<String> depois = fotosNoDetalhe(dono, carro.id());
        assertThat(depois).hasSize(4);
        assertThat(depois.get(0)).contains("nova-b");
        assertThat(depois.get(1)).isEqualTo(f.get(0));
        assertThat(depois.get(2)).contains("nova-a");
        assertThat(depois.get(3)).isEqualTo(f.get(2));
        assertThat(depois).doesNotContain(f.get(1));
        assertThat(Files.exists(arquivoLocal(f.get(1)))).isFalse();
    }

    @Test
    @DisplayName("lista vazia remove todas as fotos")
    void listaVaziaRemoveTodas() throws Exception {
        Entusiasta dono = novoColecionador("vaz");
        CarroComFotos carro = criarComFotos(dono, 2);

        salvarFotos(dono, carro.id(), List.of())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotosCarro.length()").value(0))
                .andExpect(jsonPath("$.fotoCapa").doesNotExist());
        carro.fotos().forEach(url -> assertThat(Files.exists(arquivoLocal(url))).isFalse());
    }

    @Test
    @DisplayName("aceita 5 fotos e rejeita 6 (422), sem mudar nada")
    void limiteDeCinco() throws Exception {
        Entusiasta dono = novoColecionador("lim");
        CarroComFotos carro = criarComFotos(dono, 4);
        List<String> f = carro.fotos();

        List<String> cinco = new ArrayList<>(f);
        cinco.add("novo:0");
        salvarFotos(dono, carro.id(), cinco, arquivo("quinta.png")).andExpect(status().isOk());

        List<String> atuais = fotosNoDetalhe(dono, carro.id());
        List<String> seis = new ArrayList<>(atuais);
        seis.add("novo:0");
        salvarFotos(dono, carro.id(), seis, arquivo("sexta.png")).andExpect(status().isUnprocessableEntity());
        assertThat(fotosNoDetalhe(dono, carro.id())).containsExactlyElementsOf(atuais);
    }

    @Test
    @DisplayName("cadastro com 6 fotos -> 422 e NENHUM arquivo gravado no storage")
    void cadastroAcimaDoLimiteNaoGravaArquivo() throws Exception {
        Entusiasta dono = novoColecionador("sto");
        long antes = arquivosNoStorage("colecionador", dono.getId());

        MockMultipartHttpServletRequestBuilder seis = multipart(BASE)
                .file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placaUnico()).getBytes()));
        for (int i = 1; i <= 6; i++) {
            seis.file(arquivo("excesso" + i + ".png"));
        }
        mockMvc.perform(seis.with(csrfToken()).header("Authorization", tokenDe(dono)))
                .andExpect(status().isUnprocessableEntity());

        assertThat(arquivosNoStorage("colecionador", dono.getId())).isEqualTo(antes);
    }

    @Test
    @DisplayName("salvar fotos acima do limite -> 422 e NENHUM arquivo novo no storage (as atuais continuam)")
    void edicaoAcimaDoLimiteNaoGravaArquivo() throws Exception {
        Entusiasta dono = novoColecionador("sted");
        CarroComFotos carro = criarComFotos(dono, 4);
        long antes = arquivosNoStorage("colecionador", dono.getId());

        List<String> seis = new ArrayList<>(carro.fotos());
        seis.add("novo:0");
        seis.add("novo:1");
        salvarFotos(dono, carro.id(), seis, arquivo("x1.png"), arquivo("x2.png"))
                .andExpect(status().isUnprocessableEntity());

        assertThat(arquivosNoStorage("colecionador", dono.getId())).isEqualTo(antes);
        assertThat(fotosNoDetalhe(dono, carro.id())).containsExactlyElementsOf(carro.fotos());
    }

    @Test
    @DisplayName("URL que nao pertence ao carro (de outro carro ou externa) -> 422")
    void urlDeFora422() throws Exception {
        Entusiasta dono = novoColecionador("for");
        CarroComFotos meu = criarComFotos(dono, 1);
        CarroComFotos outro = criarComFotos(novoColecionador("out"), 1);

        salvarFotos(dono, meu.id(), List.of(meu.fotos().get(0), outro.fotos().get(0)))
                .andExpect(status().isUnprocessableEntity());
        salvarFotos(dono, meu.id(), List.of("https://exemplo.com/qualquer.jpg"))
                .andExpect(status().isUnprocessableEntity());
        assertThat(fotosNoDetalhe(dono, meu.id())).containsExactlyElementsOf(meu.fotos());
    }

    @Test
    @DisplayName("novo:N fora do intervalo, arquivo sem posicao e item repetido -> 422")
    void contratoInvalido422() throws Exception {
        Entusiasta dono = novoColecionador("inv");
        CarroComFotos carro = criarComFotos(dono, 1);
        String atual = carro.fotos().get(0);

        salvarFotos(dono, carro.id(), List.of(atual, "novo:1"), arquivo("a.png"))
                .andExpect(status().isUnprocessableEntity());
        salvarFotos(dono, carro.id(), List.of(atual), arquivo("sem-posicao.png"))
                .andExpect(status().isUnprocessableEntity());
        salvarFotos(dono, carro.id(), List.of(atual, atual))
                .andExpect(status().isUnprocessableEntity());
        salvarFotos(dono, carro.id(), List.of("novo:0", "novo:00"), arquivo("b.png"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("fotos de carro de outro colecionador -> 403")
    void fotosDeOutroDono403() throws Exception {
        CarroComFotos carro = criarComFotos(novoColecionador("dono"), 1);

        salvarFotos(novoColecionador("intruso"), carro.id(), List.of())
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PATCH de dados nao mexe nas fotos")
    void patchDeDadosNaoMexeNasFotos() throws Exception {
        Entusiasta dono = novoColecionador("pat");
        CarroComFotos carro = criarComFotos(dono, 2);

        mockMvc.perform(patch(BASE + "/{id}", carro.id()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cor\":\"VERDE\"}")
                        .with(csrfToken()).header("Authorization", tokenDe(dono)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cor").value("VERDE"));
        assertThat(fotosNoDetalhe(dono, carro.id())).containsExactlyElementsOf(carro.fotos());
    }

    @Test
    @DisplayName("garagem traz a capa de cada carro na listagem (sem chamada de detalhe)")
    void garagemTrazCapa() throws Exception {
        Entusiasta dono = novoColecionador("gar");
        CarroComFotos comFotos = criarComFotos(dono, 2);
        CarroComFotos semFotos = criarComFotos(dono, 0);

        salvarFotos(dono, comFotos.id(), List.of(comFotos.fotos().get(1), comFotos.fotos().get(0)))
                .andExpect(status().isOk());

        String json = mockMvc.perform(get(BASE).param("tamanho", "10").header("Authorization", tokenDe(dono)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode conteudo = objectMapper.readTree(json).get("conteudo");
        for (JsonNode item : conteudo) {
            String id = item.get("idCarro").asText();
            if (id.equals(comFotos.id().toString())) {
                assertThat(item.get("fotoCapa").asText()).isEqualTo(comFotos.fotos().get(1));
            } else if (id.equals(semFotos.id().toString())) {
                assertThat(item.get("fotoCapa").isNull()).isTrue();
            }
        }
        assertThat(conteudo.size()).isEqualTo(2);
    }
}
