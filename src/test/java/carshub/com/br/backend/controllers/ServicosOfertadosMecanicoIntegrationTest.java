package carshub.com.br.backend.controllers;

import carshub.com.br.backend.models.entities.Carro;
import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.models.entities.Mecanico;
import carshub.com.br.backend.models.entities.servicos.ServicoMecanico;
import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;
import carshub.com.br.backend.models.enums.servicos.StatusServico;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados.FREIOS;
import static carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados.SUSPENSAO;
import static carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados.TROCA_DE_OLEO;
import static carshub.com.br.backend.testsupport.FabricaDeDados.LATITUDE_PADRAO;
import static carshub.com.br.backend.testsupport.FabricaDeDados.LONGITUDE_PADRAO;
import static carshub.com.br.backend.testsupport.FabricaDeDados.cnpjUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarCarro;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarChamadoMecanico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarMecanico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pagina "Servicos ofertados" do mecanico: troca de servicos com recalculo da
 * rede de chamados abertos (so para ele) e bloqueio por servico em andamento.
 * Banco MySQL real e compartilhado: as asserções olham para os chamados criados
 * aqui (contagens de "adicionados" podem incluir chamados antigos do banco).
 */
class ServicosOfertadosMecanicoIntegrationTest extends TesteIntegracaoBase {

    private static final String BASE = "/api/carshub/mecanicos/servicos-ofertados";

    private ServicoMecanico semearChamado(Entusiasta colecionador, Carro carro, StatusServico status,
                                          Mecanico proponente, List<ServicosOfertados> servicos,
                                          List<Mecanico> elegiveis) {
        ServicoMecanico servico = criarChamadoMecanico(repositorioServicoMecanico, colecionador, carro,
                proponente, status, LATITUDE_PADRAO, LONGITUDE_PADRAO);
        servico.setServicos(new ArrayList<>(servicos));
        servico.setMecanicosElegiveis(new ArrayList<>(elegiveis));
        if (status == StatusServico.PROPOSTA) {
            servico.setValorProposto(new BigDecimal("200.00"));
            servico.setDataHoraProposta(LocalDateTime.now());
        }
        return repositorioServicoMecanico.saveAndFlush(servico);
    }

    private boolean ehElegivel(UUID idServico, Mecanico mecanico) {
        return !repositorioServicoMecanico.buscarPorIdsElegiveis(List.of(idServico), mecanico.getId()).isEmpty();
    }

    private String corpo(ServicosOfertados... servicos) {
        StringBuilder lista = new StringBuilder();
        for (ServicosOfertados s : servicos) {
            if (!lista.isEmpty()) lista.append(',');
            lista.append('"').append(s.name()).append('"');
        }
        return "{\"servicosOfertados\":[" + lista + "]}";
    }

    @Test
    @DisplayName("Troca: sai dos chamados que perdeu (proposta devolvida), fica nos que cobre, entra nos novos; outros mecânicos intactos")
    void trocaRecalculaARedeSoDoMecanico() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta colecionador = criarColecionador(repositorioEntusiasta, emailUnico("col" + sufixo), cpfUnico());
        Carro carro = criarCarro(repositorioCarro, colecionador.getColecionador(), placaUnico());
        Mecanico a = criarMecanico(repositorioMecanico, emailUnico("meca" + sufixo), cnpjUnico(),
                new ArrayList<>(List.of(FREIOS, SUSPENSAO)), LATITUDE_PADRAO, LONGITUDE_PADRAO);
        Mecanico b = criarMecanico(repositorioMecanico, emailUnico("mecb" + sufixo), cnpjUnico(),
                new ArrayList<>(List.of(FREIOS, SUSPENSAO)), LATITUDE_PADRAO, LONGITUDE_PADRAO);

        // X: Freios, proposta de A (continua coberto) | Y: Freios+Suspensao, proposta de A (perdido)
        // Z: Troca de oleo, A nao elegivel (passa a cobrir)
        ServicoMecanico x = semearChamado(colecionador, carro, StatusServico.PROPOSTA, a, List.of(FREIOS), List.of(a, b));
        ServicoMecanico y = semearChamado(colecionador, carro, StatusServico.PROPOSTA, a, List.of(FREIOS, SUSPENSAO), List.of(a, b));
        ServicoMecanico z = semearChamado(colecionador, carro, StatusServico.SOLICITADO, null, List.of(TROCA_DE_OLEO), List.of());

        mockMvc.perform(get(BASE).header("Authorization", tokenDe(a)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.possuiServicoAtivo").value(false))
                .andExpect(jsonPath("$.servicosOfertados.length()").value(2));

        // Simulacao: nada e gravado
        mockMvc.perform(post(BASE + "/simulacao").with(csrfToken())
                        .header("Authorization", tokenDe(a))
                        .contentType("application/json").content(corpo(FREIOS, TROCA_DE_OLEO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chamadosRemovidos").value(1))
                .andExpect(jsonPath("$.propostasRetiradas").value(1));
        assertThat(ehElegivel(y.getId(), a)).isTrue();
        assertThat(repositorioServicoMecanico.findById(y.getId()).orElseThrow().getStatus()).isEqualTo(StatusServico.PROPOSTA);

        mockMvc.perform(put(BASE).with(csrfToken())
                        .header("Authorization", tokenDe(a))
                        .contentType("application/json").content(corpo(FREIOS, TROCA_DE_OLEO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chamadosRemovidos").value(1))
                .andExpect(jsonPath("$.propostasRetiradas").value(1));

        // Y: A saiu e a proposta voltou para a rede; B continua
        ServicoMecanico yDepois = repositorioServicoMecanico.findById(y.getId()).orElseThrow();
        assertThat(yDepois.getStatus()).isEqualTo(StatusServico.SOLICITADO);
        assertThat(yDepois.getMecanico()).isNull();
        assertThat(ehElegivel(y.getId(), a)).isFalse();
        assertThat(ehElegivel(y.getId(), b)).isTrue();

        // X: ainda coberto -> proposta de A permanece
        ServicoMecanico xDepois = repositorioServicoMecanico.findById(x.getId()).orElseThrow();
        assertThat(xDepois.getStatus()).isEqualTo(StatusServico.PROPOSTA);
        assertThat(xDepois.getMecanico().getId()).isEqualTo(a.getId());
        assertThat(ehElegivel(x.getId(), a)).isTrue();
        assertThat(ehElegivel(x.getId(), b)).isTrue();

        // Z: A passou a cobrir; B (sem troca de oleo) nao entrou
        assertThat(ehElegivel(z.getId(), a)).isTrue();
        assertThat(ehElegivel(z.getId(), b)).isFalse();

        mockMvc.perform(get(BASE).header("Authorization", tokenDe(a)))
                .andExpect(jsonPath("$.servicosOfertados.length()").value(2))
                .andExpect(jsonPath("$.servicosOfertados[1]").value("TROCA_DE_OLEO"));
    }

    @Test
    @DisplayName("Serviço PENDENTE bloqueia a troca (GET sinaliza, simulação e PUT dão 409)")
    void servicoAtivoBloqueiaTroca() throws Exception {
        String sufixo = sufixoUnico();
        Entusiasta colecionador = criarColecionador(repositorioEntusiasta, emailUnico("col" + sufixo), cpfUnico());
        Carro carro = criarCarro(repositorioCarro, colecionador.getColecionador(), placaUnico());
        Mecanico mecanico = criarMecanico(repositorioMecanico, emailUnico("mec" + sufixo), cnpjUnico(),
                new ArrayList<>(List.of(FREIOS)), LATITUDE_PADRAO, LONGITUDE_PADRAO);
        semearChamado(colecionador, carro, StatusServico.PENDENTE, mecanico, List.of(FREIOS), List.of(mecanico));

        mockMvc.perform(get(BASE).header("Authorization", tokenDe(mecanico)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.possuiServicoAtivo").value(true));

        mockMvc.perform(post(BASE + "/simulacao").with(csrfToken())
                        .header("Authorization", tokenDe(mecanico))
                        .contentType("application/json").content(corpo(SUSPENSAO)))
                .andExpect(status().isConflict());

        mockMvc.perform(put(BASE).with(csrfToken())
                        .header("Authorization", tokenDe(mecanico))
                        .contentType("application/json").content(corpo(SUSPENSAO)))
                .andExpect(status().isConflict());

        assertThat(repositorioMecanico.findById(mecanico.getId()).orElseThrow().getServicos()).containsExactly(FREIOS);
    }

    @Test
    @DisplayName("Lista vazia é recusada (400)")
    void listaVaziaRecusada() throws Exception {
        Mecanico mecanico = criarMecanico(repositorioMecanico, emailUnico("mec" + sufixoUnico()), cnpjUnico(),
                new ArrayList<>(List.of(FREIOS)), LATITUDE_PADRAO, LONGITUDE_PADRAO);

        mockMvc.perform(put(BASE).with(csrfToken())
                        .header("Authorization", tokenDe(mecanico))
                        .contentType("application/json").content("{\"servicosOfertados\":[]}"))
                .andExpect(status().isBadRequest());
    }
}
