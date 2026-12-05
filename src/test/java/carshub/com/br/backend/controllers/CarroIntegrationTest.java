package carshub.com.br.backend.controllers;

import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.tiposUsuarios.TipoUsuario;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarCarro;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CRUD de carros do colecionador. Banco MySQL real: os dados PERMANECEM no banco.
 */
class CarroIntegrationTest extends TesteIntegracaoBase {

    private static final String BASE = "/api/carshub/colecionador/carros";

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

    private UUID criarViaApi(Entusiasta entusiasta, String placa) throws Exception {
        MvcResult criado = mockMvc.perform(multipart(BASE).with(csrfToken())
                        .file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placa).getBytes()))
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placa").value(placa))
                .andReturn();
        return UUID.fromString(objectMapper.readTree(criado.getResponse().getContentAsString())
                .get("idCarro").asText());
    }

    private Entusiasta criarEntusiastaSemGaragem(String marcador) {
        Entusiasta entusiasta = new Entusiasta();
        entusiasta.setLogin(emailUnico(marcador));
        entusiasta.setSenha(carshub.com.br.backend.testsupport.FabricaDeDados.SENHA_PADRAO);
        entusiasta.setNome("Entusiasta " + marcador);
        entusiasta.setDataNascimento(LocalDate.of(1990, 1, 15));
        entusiasta.setTelefone("11999999999");
        entusiasta.setTipoUsuario(TipoUsuario.ENTUSIASTA);
        entusiasta.setAtivo(true);
        entusiasta.setPossuiCarros(false);
        return repositorioEntusiasta.saveAndFlush(entusiasta);
    }

    @Test
    @DisplayName("criar carro transforma o entusiasta em colecionador; listar, editar e excluir")
    void cicloDeVidaDoCarro() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta entusiasta = criarEntusiastaSemGaragem("car" + sufixo);

        String placa = placaUnico();
        UUID idCarro = criarViaApi(entusiasta, placa);

        Entusiasta atualizado = repositorioEntusiasta.findById(entusiasta.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(atualizado.getPossuiCarros()).isTrue();

        mockMvc.perform(get(BASE).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                // AJUSTE 1.1: a garagem agora devolve o envelope PaginaRespostaDTO.
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.totalElementos").value(1));

        // F13: o detalhe devolve TODOS os campos do carro (inclusive fotos)
        mockMvc.perform(get(BASE + "/{id}", idCarro).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarro").value(idCarro.toString()))
                .andExpect(jsonPath("$.ano").value(2015))
                .andExpect(jsonPath("$.marca").value("VOLKSWAGEN"))
                .andExpect(jsonPath("$.modelo").value("VOLKSWAGEN_GOL"))
                .andExpect(jsonPath("$.cor").value("PRATA"))
                .andExpect(jsonPath("$.carroceria").value("HATCH"))
                .andExpect(jsonPath("$.nomeProprietario").value(atualizado.getNome()))
                .andExpect(jsonPath("$.fotosCarro.length()").value(0));

        // PUT (JSON): substitui os dados; as fotos sao editadas pelo endpoint proprio
        mockMvc.perform(put(BASE + "/{id}", idCarro).with(csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoCarro(placa).replace("\"modelo\":\"VOLKSWAGEN_GOL\"", "\"modelo\":\"VOLKSWAGEN_GOLF\""))
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("VOLKSWAGEN_GOLF"));

        // PATCH (JSON): so os campos enviados
        mockMvc.perform(patch(BASE + "/{id}", idCarro).with(csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cor\":\"AZUL\"}")
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cor").value("AZUL"))
                .andExpect(jsonPath("$.fotosCarro.length()").value(0));

        org.assertj.core.api.Assertions.assertThat(
                        repositorioCarro.findById(idCarro).orElseThrow().getCor())
                .isEqualTo(Cor.AZUL);

        mockMvc.perform(delete(BASE + "/{id}", idCarro).with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE + "/{id}", idCarro).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("carro aceita 5 fotos no POST; 6 arquivos retornam 422 (limite de app.fotos.maximo)")
    void limiteDeCincoFotos() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta entusiasta = criarColecionador(repositorioEntusiasta, emailUnico("lim" + sufixo), cpfUnico());

        var cinco = multipart(BASE).file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placaUnico()).getBytes()));
        for (int i = 1; i <= 5; i++) {
            cinco.file(new MockMultipartFile("arquivos", "f" + i + ".png", "image/png", new byte[]{(byte) i}));
        }
        mockMvc.perform(cinco.with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fotosCarro.length()").value(5));

        var seis = multipart(BASE).file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placaUnico()).getBytes()));
        for (int i = 1; i <= 6; i++) {
            seis.file(new MockMultipartFile("arquivos", "f" + i + ".png", "image/png", new byte[]{(byte) i}));
        }
        mockMvc.perform(seis.with(csrfToken()).header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("marca, modelo e cor so da lista: modelo de outra marca -> 422; texto livre -> 400; OUTRO vale para qualquer marca")
    void marcaModeloCorDaLista() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta entusiasta = criarColecionador(repositorioEntusiasta, emailUnico("cat" + sufixo), cpfUnico());

        // Modelo de outra marca no cadastro -> 422 (nada e criado).
        String golDaFiat = corpoCarro(placaUnico()).replace("\"marca\":\"VOLKSWAGEN\"", "\"marca\":\"FIAT\"");
        mockMvc.perform(multipart(BASE).with(csrfToken())
                        .file(new MockMultipartFile("dados", "", "application/json", golDaFiat.getBytes()))
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isUnprocessableEntity());

        // Texto livre (fora da lista) -> 400.
        String textoLivre = corpoCarro(placaUnico()).replace("\"cor\":\"PRATA\"", "\"cor\":\"Prata\"");
        mockMvc.perform(multipart(BASE).with(csrfToken())
                        .file(new MockMultipartFile("dados", "", "application/json", textoLivre.getBytes()))
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isBadRequest());

        String placa = placaUnico();
        UUID idCarro = criarViaApi(entusiasta, placa);

        // PATCH so da marca: o modelo atual (Gol) nao e da Fiat -> 422 e nada muda.
        mockMvc.perform(patch(BASE + "/{id}", idCarro).with(csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"marca\":\"FIAT\"}")
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isUnprocessableEntity());

        // PATCH de marca + modelo juntos e coerentes -> ok.
        mockMvc.perform(patch(BASE + "/{id}", idCarro).with(csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"marca\":\"FIAT\",\"modelo\":\"FIAT_UNO\"}")
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marca").value("FIAT"))
                .andExpect(jsonPath("$.modelo").value("FIAT_UNO"));

        // OUTRO serve para qualquer marca, inclusive OUTRA.
        mockMvc.perform(patch(BASE + "/{id}", idCarro).with(csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"marca\":\"OUTRA\",\"modelo\":\"OUTRO\",\"cor\":\"OUTRA\"}")
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marca").value("OUTRA"))
                .andExpect(jsonPath("$.modelo").value("OUTRO"))
                .andExpect(jsonPath("$.cor").value("OUTRA"));
    }

    @Test
    @DisplayName("placa duplicada retorna 409")
    void placaDuplicada409() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta entusiasta = criarColecionador(repositorioEntusiasta, emailUnico("pdup" + sufixo), cpfUnico());
        String placa = placaUnico();

        criarViaApi(entusiasta, placa);

        mockMvc.perform(multipart(BASE).with(csrfToken())
                        .file(new MockMultipartFile("dados", "", "application/json", corpoCarro(placa).getBytes()))
                        .header("Authorization", tokenDe(entusiasta)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("carro de outro colecionador retorna 403")
    void carroDeOutroDono403() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta dono = criarColecionador(repositorioEntusiasta, emailUnico("don" + sufixo), cpfUnico());
        Entusiasta intruso = criarColecionador(repositorioEntusiasta, emailUnico("int" + sufixo), cpfUnico());

        carshub.com.br.backend.models.entities.Carro carro = criarCarro(repositorioCarro,
                dono.getColecionador(), placaUnico());

        mockMvc.perform(get(BASE + "/{id}", carro.getId()).header("Authorization", tokenDe(intruso)))
                .andExpect(status().isForbidden());
    }
}
