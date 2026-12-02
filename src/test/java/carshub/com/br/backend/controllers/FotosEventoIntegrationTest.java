package carshub.com.br.backend.controllers;

import carshub.com.br.backend.models.dtos.geocodificacao.LocalizacaoGeocodificadaDTO;
import carshub.com.br.backend.models.dtos.servicos.EnderecoOcorrenciaDTO;
import carshub.com.br.backend.models.entities.OrganizadorEvento;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cnpjUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarOrganizador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FOTOS do evento — edicao independente dos dados (PUT .../{idEvento}/fotos),
 * ordem/capa persistidas e refletidas no catalogo publico.
 */
class FotosEventoIntegrationTest extends TesteIntegracaoBase {

    private static final String BASE = "/api/carshub/organizadores/eventos";
    private static final String DIA = java.time.LocalDate.now().plusYears(1).toString();

    private OrganizadorEvento organizador;

    @BeforeEach
    void preparar() {
        organizador = criarOrganizador(repositorioOrganizadorEvento, emailUnico("orgfoto"), cnpjUnico());
        Mockito.when(servicoGeocodificacao.geocodificarEndereco(anyString()))
                .thenReturn(new LocalizacaoGeocodificadaDTO(-23.5505, -46.6333, "Rua A, 1 - Centro",
                        EnderecoOcorrenciaDTO.vazio()));
    }

    private static MockMultipartFile arquivo(String nome) {
        return new MockMultipartFile("arquivos", nome, "image/png", nome.getBytes());
    }

    private static List<String> lista(JsonNode array) {
        List<String> valores = new ArrayList<>();
        array.forEach(no -> valores.add(no.asText()));
        return valores;
    }

    private record EventoComFotos(UUID id, List<String> fotos) {
    }

    private EventoComFotos criarComFotos(OrganizadorEvento dono, int quantidade) throws Exception {
        String corpo = """
                {"nome":"Encontro de Fotos","descricao":"Evento com fotos","preco":10.00,
                 "limiteParticipantes":10,"rua":"Rua A","numero":"1","bairro":"Centro",
                 "cidade":"Sao Paulo","uf":"SP","cep":"01310100",
                 "dataHoraInicio":"%sT09:00:00","dataHoraFim":"%sT18:00:00"}
                """.formatted(DIA, DIA).replace("\n", "");
        MockMultipartHttpServletRequestBuilder requisicao = multipart(BASE)
                .file(new MockMultipartFile("dados", "", "application/json", corpo.getBytes()));
        for (int i = 1; i <= quantidade; i++) {
            requisicao.file(arquivo("evento" + i + ".png"));
        }
        String json = mockMvc.perform(requisicao.with(csrfToken()).header("Authorization", tokenDe(dono)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode resposta = objectMapper.readTree(json);
        return new EventoComFotos(UUID.fromString(resposta.get("idEvento").asText()), lista(resposta.get("urlFotoEvento")));
    }

    private ResultActions salvarFotos(OrganizadorEvento dono, UUID idEvento, List<String> fotos,
                                      MockMultipartFile... novos) throws Exception {
        String dados = objectMapper.writeValueAsString(Map.of("fotos", fotos));
        MockMultipartHttpServletRequestBuilder requisicao = multipart(HttpMethod.PUT, BASE + "/{id}/fotos", idEvento);
        requisicao.file(new MockMultipartFile("dados", "", "application/json", dados.getBytes()));
        for (MockMultipartFile novo : novos) {
            requisicao.file(novo);
        }
        return mockMvc.perform(requisicao.with(csrfToken()).header("Authorization", tokenDe(dono)));
    }

    private List<String> fotosNoDetalhe(UUID idEvento) throws Exception {
        String json = mockMvc.perform(get(BASE + "/{id}", idEvento).header("Authorization", tokenDe(organizador)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return lista(objectMapper.readTree(json).get("urlFotoEvento"));
    }

    // ------------------------------------------------------------------

    @Test
    @DisplayName("evento que comeca HOJE, daqui a 1 hora, e aceito (compara data e hora)")
    void eventoHojeDaquiAUmaHora() throws Exception {
        java.time.LocalDateTime inicio = java.time.LocalDateTime.now().plusHours(1).withSecond(0).withNano(0);
        java.time.LocalDateTime fim = inicio.plusHours(2);
        String corpo = """
                {"nome":"Encontro Hoje","descricao":"Comeca em 1 hora","preco":0.00,
                 "limiteParticipantes":10,"rua":"Rua A","numero":"1","bairro":"Centro",
                 "cidade":"Sao Paulo","uf":"SP","cep":"01310100",
                 "dataHoraInicio":"%s","dataHoraFim":"%s"}
                """.formatted(inicio, fim).replace("\n", "");
        mockMvc.perform(multipart(BASE).file(new MockMultipartFile("dados", "", "application/json", corpo.getBytes()))
                        .with(csrfToken()).header("Authorization", tokenDe(organizador)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("evento aceita 5 fotos no cadastro, na ordem enviada")
    void cadastroComCincoFotos() throws Exception {
        EventoComFotos evento = criarComFotos(organizador, 5);
        assertThat(evento.fotos()).hasSize(5);
        assertThat(evento.fotos().get(0)).contains("evento1");
        assertThat(evento.fotos().get(4)).contains("evento5");
    }

    @Test
    @DisplayName("trocar so a 2a foto, mudar a capa e a ordem persistir (detalhe e catalogo)")
    void trocarPosicaoECapa() throws Exception {
        EventoComFotos evento = criarComFotos(organizador, 3);
        List<String> f = evento.fotos();

        salvarFotos(organizador, evento.id(), List.of(f.get(2), "novo:0", f.get(0)), arquivo("nova.png"))
                .andExpect(status().isOk());

        List<String> depois = fotosNoDetalhe(evento.id());
        assertThat(depois).hasSize(3);
        assertThat(depois.get(0)).isEqualTo(f.get(2));
        assertThat(depois.get(1)).contains("nova");
        assertThat(depois.get(2)).isEqualTo(f.get(0));
        assertThat(depois).doesNotContain(f.get(1));

        // Catalogo publico (o detalhe do catalogo traz as fotos na mesma ordem).
        mockMvc.perform(get("/api/carshub/eventos/{id}", evento.id()).header("Authorization", tokenDe(organizador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotos[0]").value(f.get(2)));
    }

    @Test
    @DisplayName("6 fotos -> 422 sem gravar nada; URL de outro evento -> 422")
    void limiteEUrlDeFora() throws Exception {
        EventoComFotos evento = criarComFotos(organizador, 5);
        long antes = arquivosNoStorage("organizador", organizador.getId());

        List<String> seis = new ArrayList<>(evento.fotos());
        seis.add("novo:0");
        salvarFotos(organizador, evento.id(), seis, arquivo("sexta.png"))
                .andExpect(status().isUnprocessableEntity());
        assertThat(arquivosNoStorage("organizador", organizador.getId())).isEqualTo(antes);

        OrganizadorEvento outro = criarOrganizador(repositorioOrganizadorEvento, emailUnico("orgout"), cnpjUnico());
        EventoComFotos alheio = criarComFotos(outro, 1);
        salvarFotos(organizador, evento.id(), List.of(alheio.fotos().get(0)))
                .andExpect(status().isUnprocessableEntity());
        assertThat(fotosNoDetalhe(evento.id())).containsExactlyElementsOf(evento.fotos());
    }

    @Test
    @DisplayName("fotos de evento de outro organizador -> 403/404 e PATCH de dados nao mexe nas fotos")
    void donoEPatch() throws Exception {
        EventoComFotos evento = criarComFotos(organizador, 2);

        OrganizadorEvento intruso = criarOrganizador(repositorioOrganizadorEvento, emailUnico("orgint"), cnpjUnico());
        int statusIntruso = salvarFotos(intruso, evento.id(), List.of()).andReturn().getResponse().getStatus();
        assertThat(statusIntruso).isIn(403, 404);

        mockMvc.perform(patch(BASE + "/{id}", evento.id()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preco\":30.00}")
                        .with(csrfToken()).header("Authorization", tokenDe(organizador)))
                .andExpect(status().isOk());
        assertThat(fotosNoDetalhe(evento.id())).containsExactlyElementsOf(evento.fotos());
    }
}
