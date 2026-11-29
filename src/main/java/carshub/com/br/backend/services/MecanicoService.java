package carshub.com.br.backend.services;

import carshub.com.br.backend.exceptions.MecanicoComServicoAtivoException;
import carshub.com.br.backend.exceptions.PerfilIncompativelException;
import carshub.com.br.backend.exceptions.RecursoNaoEncontradoException;
import carshub.com.br.backend.models.dtos.AlteracaoSenhaDTO;
import carshub.com.br.backend.models.dtos.LatitudeLongitudeDTO;
import carshub.com.br.backend.models.dtos.PerfilUsuarioDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ImpactoServicosOfertadosDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ServicosOfertadosMecanicoDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ServicosOfertadosPutDTO;
import carshub.com.br.backend.models.dtos.perfis.patches.PerfilMecanicoPatchDTO;
import carshub.com.br.backend.models.dtos.perfis.puts.PerfilMecanicoPutDTO;
import carshub.com.br.backend.models.entities.Mecanico;
import carshub.com.br.backend.models.entities.PrestadorServico;
import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;
import carshub.com.br.backend.repositories.MecanicoRepository;
import carshub.com.br.backend.repositories.PrestadorServicoRepository;
import carshub.com.br.backend.services.credenciais.AlteracaoSenhaService;
import carshub.com.br.backend.services.geocodificacao.GeocodificacaoService;
import carshub.com.br.backend.services.servicos.ServicoMecanicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MecanicoService {

    private final PrestadorServicoRepository repositorioPrestadorServico;
    private final AlteracaoSenhaService servicoAlteracaoSenha;
    private final MecanicoRepository repositorioMecanico;
    private final ServicoMecanicoService servicoServicoMecanico;

    /** REGRA 4.1: GET do proprio perfil (com latitude/longitude, somente leitura). */
    @Transactional(readOnly = true)
    public PerfilUsuarioDTO buscarPerfil(UUID id) {
        return new PerfilUsuarioDTO(buscarEValidarMecanico(id));
    }

    @Transactional
    public Mecanico substituirPerfil(UUID id, PerfilMecanicoPutDTO dados) {
        Mecanico mecanico = buscarEValidarMecanico(id);

        mecanico.setNome(dados.nome());
        mecanico.setTelefone(dados.telefone());

        return repositorioPrestadorServico.save(mecanico);
    }

    @Transactional
    public Mecanico atualizarPerfilCondicional(UUID id, PerfilMecanicoPatchDTO dados) {
        Mecanico mecanico = buscarEValidarMecanico(id);

        if (dados.nome() != null && !dados.nome().isBlank()) mecanico.setNome(dados.nome());
        if (dados.telefone() != null && !dados.telefone().isBlank()) mecanico.setTelefone(dados.telefone());

        return repositorioPrestadorServico.save(mecanico);
    }

    // --- Servicos ofertados (pagina propria; saiu do PUT/PATCH de perfil) ---

    @Transactional(readOnly = true)
    public ServicosOfertadosMecanicoDTO buscarServicosOfertados(UUID id) {
        Mecanico mecanico = buscarEValidarMecanico(id);
        return new ServicosOfertadosMecanicoDTO(
                new ArrayList<>(mecanico.getServicos()),
                servicoServicoMecanico.possuiServicoAtivo(id));
    }

    /** Metricas mostradas antes da confirmacao: nada e gravado. */
    @Transactional(readOnly = true)
    public ImpactoServicosOfertadosDTO simularServicosOfertados(UUID id, ServicosOfertadosPutDTO dados) {
        buscarEValidarMecanico(id);
        exigirSemServicoAtivo(id);
        return servicoServicoMecanico.simularTrocaDeServicos(id, normalizar(dados.servicosOfertados()));
    }

    /**
     * Troca os servicos ofertados e recalcula a rede de chamados abertos SO deste
     * mecanico. A linha do mecanico fica travada (FOR UPDATE) ate o commit, entao
     * aceite/envio de proposta dele concorrentes esperam e veem o estado final.
     */
    @Transactional
    public ImpactoServicosOfertadosDTO atualizarServicosOfertados(UUID id, ServicosOfertadosPutDTO dados) {
        List<ServicosOfertados> novosServicos = normalizar(dados.servicosOfertados());

        Mecanico mecanico = repositorioMecanico.travarPorId(id)
                .orElseGet(() -> buscarEValidarMecanico(id));
        exigirSemServicoAtivo(id);

        mecanico.setServicos(new ArrayList<>(novosServicos));
        repositorioMecanico.save(mecanico);

        return servicoServicoMecanico.recalcularRedeDoMecanico(id, novosServicos);
    }

    private void exigirSemServicoAtivo(UUID id) {
        if (servicoServicoMecanico.possuiServicoAtivo(id)) {
            throw new MecanicoComServicoAtivoException(
                    "Você tem serviço em andamento (pendente ou no local). "
                            + "Finalize-o para poder alterar os serviços ofertados.");
        }
    }

    /** Sem nulos e sem repetidos, preservando a ordem marcada. */
    private static List<ServicosOfertados> normalizar(List<ServicosOfertados> servicos) {
        List<ServicosOfertados> normalizados = new ArrayList<>(new LinkedHashSet<>(
                servicos.stream().filter(Objects::nonNull).toList()));
        if (normalizados.isEmpty()) {
            throw new IllegalArgumentException("A lista de serviços ofertados não pode ser vazia");
        }
        return normalizados;
    }

    @Transactional
    public Mecanico atualizarLocalizacao(UUID id, LatitudeLongitudeDTO dados) {
        Mecanico mecanico = buscarEValidarMecanico(id);

        if (dados.latitude() == null || dados.longitude() == null) {
            throw new IllegalArgumentException("Informe latitude e longitude para atualizar a localização.");
        }

        mecanico.setLatitude(GeocodificacaoService.normalizarCoordenada(dados.latitude()));
        mecanico.setLongitude(GeocodificacaoService.normalizarCoordenada(dados.longitude()));

        return repositorioPrestadorServico.save(mecanico);
    }

    // --- Alteracao de senha (fluxo logado) ---

    @Transactional
    public void solicitarCodigoAlteracaoSenha(UUID id) {
        servicoAlteracaoSenha.solicitarCodigoAlteracao(buscarEValidarMecanico(id));
    }

    @Transactional
    public void alterarSenha(UUID id, AlteracaoSenhaDTO dados) {
        servicoAlteracaoSenha.alterarSenha(buscarEValidarMecanico(id), dados);
    }

    private Mecanico buscarEValidarMecanico(UUID id) {
        PrestadorServico prestador = repositorioPrestadorServico.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão inválida: Prestador não encontrado."));

        if (!(prestador instanceof Mecanico mecanico)) {
            throw new PerfilIncompativelException("Acesso Negado: O perfil selecionado não é de um Mecânico.");
        }
        return mecanico;
    }
}