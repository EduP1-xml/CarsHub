package carshub.com.br.backend.services;

import carshub.com.br.backend.exceptions.PerfilIncompativelException;
import carshub.com.br.backend.exceptions.RecursoNaoEncontradoException;
import carshub.com.br.backend.exceptions.RegraDeNegocioException;
import carshub.com.br.backend.models.dtos.PaginaRespostaDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoPatchDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoPutDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoRegistroDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoRespostaDTO;
import carshub.com.br.backend.models.dtos.geocodificacao.LocalizacaoGeocodificadaDTO;
import carshub.com.br.backend.models.dtos.clubes.FiltroCarroDTO;
import carshub.com.br.backend.models.entities.Evento;
import carshub.com.br.backend.models.entities.FiltroCarro;
import carshub.com.br.backend.models.entities.OrganizadorEvento;
import carshub.com.br.backend.models.enums.eventos.StatusEvento;
import carshub.com.br.backend.repositories.EventoRepository;
import carshub.com.br.backend.repositories.OrganizadorEventoRepository;
import carshub.com.br.backend.services.clubes.CarregadorFiltroCarro;
import carshub.com.br.backend.services.clubes.FiltroCarroMapper;
import carshub.com.br.backend.services.file.FileStorageService;
import carshub.com.br.backend.services.file.ValidadorFotos;
import carshub.com.br.backend.services.geocodificacao.GeocodificacaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * CRUD do evento pelo organizador.
 *
 * GEOLOCALIZACAO: o endereco do evento e SEMPRE digitado a mao (rua/numero/bairro),
 * entao as coordenadas do pino no mapa vem da Geocoding API (chamada do BACK).
 * A geocodificacao roda no create, no PUT e no PATCH quando o endereco muda; ela e
 * BLOQUEANTE de proposito: sem coordenada o evento nao teria pino, que e requisito
 * do produto. Falha de endereco -> 422; falha do servico de mapas -> 502/503/504.
 *
 * A chamada acontece ANTES de gravar qualquer coisa e antes do upload das fotos,
 * para nao deixar arquivo orfao no disco quando o endereco nao for resolvido.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventoService {

    private final EventoRepository repositorioEvento;
    private final OrganizadorEventoRepository repositorioOrganizador;
    private final FileStorageService servicoArmazenamentoArquivo;
    private final GeocodificacaoService servicoGeocodificacao;
    private final CarregadorFiltroCarro carregadorFiltroCarro;
    private final ValidadorFotos validadorFotos;

    @Transactional
    public EventoRespostaDTO criarEvento(EventoRegistroDTO dados, List<MultipartFile> arquivos, UUID idOrganizador) {
        validarConflitoDeDatas(dados.dataHoraInicio(), dados.dataHoraFim());

        OrganizadorEvento organizador = repositorioOrganizador.findById(idOrganizador)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão inválida: Organizador não encontrado."));

        validadorFotos.validarQuantidade((int) ValidadorFotos.contarArquivos(arquivos));

        Evento evento = new Evento();
        mapearRegistroDtoParaEntidade(evento, dados);
        evento.setOrganizadorEvento(organizador);

        // Antes do upload: se o endereco nao for resolvido, nenhum arquivo fica no disco.
        preencherCoordenadasDoEvento(evento);

        List<String> urlsFotos = new ArrayList<>();
        if (arquivos != null && !arquivos.isEmpty()) {
            for (MultipartFile arquivo : arquivos) {
                if (arquivo != null && !arquivo.isEmpty()) {
                    String uriDownloadArquivo = servicoArmazenamentoArquivo.salvarArquivo(arquivo, "organizador", idOrganizador);
                    urlsFotos.add(uriDownloadArquivo);
                }
            }
        }
        servicoArmazenamentoArquivo.excluirSeTransacaoFalhar(urlsFotos);
        evento.setUrlFotoEvento(urlsFotos);

        Evento eventoSalvo = repositorioEvento.save(evento);
        return mapearEntidadeParaResponse(eventoSalvo);
    }

    /**
     * AJUSTE 1.1: meus eventos paginados NATIVO (Page no SQL), do mais recente
     * (data de inicio) para o mais antigo.
     */
    @Transactional(readOnly = true)
    public Page<EventoRespostaDTO> listarMeusEventos(UUID idOrganizador, int pagina, int tamanho) {
        if (!repositorioOrganizador.existsById(idOrganizador)) {
            throw new RecursoNaoEncontradoException("Sessão inválida.");
        }

        Page<Evento> paginaEventos = repositorioEvento
                .findAllByOrganizadorEvento_IdOrderByDataHoraInicioDesc(
                        idOrganizador, PaginaRespostaDTO.pageRequest(pagina, tamanho));

        // CLUBES: os filtros de carro da pagina vem EM LOTE (sem inicializar cada proxy).
        Map<UUID, UUID> filtroPorEvento = new HashMap<>();
        List<UUID> idsDaPagina = paginaEventos.getContent().stream().map(Evento::getId).toList();
        if (!idsDaPagina.isEmpty()) {
            for (Object[] linha : repositorioEvento.buscarIdsDosFiltros(idsDaPagina)) {
                filtroPorEvento.put((UUID) linha[0], (UUID) linha[1]);
            }
        }
        Map<UUID, FiltroCarro> filtros = carregadorFiltroCarro.carregar(filtroPorEvento.values());

        return paginaEventos.map(evento -> mapearEntidadeParaResponse(evento,
                FiltroCarroMapper.paraDTO(filtros.get(filtroPorEvento.get(evento.getId())))));
    }

    @Transactional(readOnly = true)
    public EventoRespostaDTO buscarMeuEventoPorId(UUID idEvento, UUID idOrganizador) {
        Evento evento = verificarPropriedadeDoEvento(idEvento, idOrganizador);
        return mapearEntidadeParaResponse(evento);
    }

    @Transactional
    public EventoRespostaDTO substituirEvento(UUID idEvento, EventoPutDTO dados, List<MultipartFile> arquivos, UUID idOrganizador) {
        validarConflitoDeDatas(dados.dataHoraInicio(), dados.dataHoraFim());

        Evento evento = verificarPropriedadeDoEvento(idEvento, idOrganizador);

        // Bloqueia a alteração da data de início se o evento já começou e a pessoa tentou mudar essa data
        if (evento.getDataHoraInicio().isBefore(LocalDateTime.now()) && !evento.getDataHoraInicio().equals(dados.dataHoraInicio())) {
            throw new RegraDeNegocioException("Não é possível alterar a data de início de um evento que já começou.");
        }

        // F31: so re-geocodifica quando o ENDERECO mudou. Endereco igual mantem
        // as coordenadas ja gravadas (sem chamada de API desnecessaria).
        boolean enderecoAlterado = !dados.rua().equals(evento.getRua())
                || !dados.numero().equals(evento.getNumero())
                || !java.util.Objects.equals(dados.bairro(), evento.getBairro())
                || !dados.cidade().equals(evento.getCidade())
                || !dados.uf().equals(evento.getUf())
                || !dados.cep().equals(evento.getCep());

        mapearPutDtoParaEntidade(evento, dados);

        if (enderecoAlterado) {
            preencherCoordenadasDoEvento(evento);
        }

        // AVISO 7.9: PUT multipart — quando ha arquivos, as fotos sao substituidas.
        substituirFotosSeHouverArquivos(evento, arquivos, dados.urlFotoEvento(), idOrganizador);

        Evento eventoAtualizado = repositorioEvento.save(evento);

        return mapearEntidadeParaResponse(eventoAtualizado);
    }

    @Transactional
    public EventoRespostaDTO atualizarEventoCondicional(UUID idEvento, EventoPatchDTO dados, List<MultipartFile> arquivos, UUID idOrganizador) {
        Evento evento = verificarPropriedadeDoEvento(idEvento, idOrganizador);

        LocalDateTime novaDataInicio = dados.dataHoraInicio() != null ? dados.dataHoraInicio() : evento.getDataHoraInicio();
        LocalDateTime novaDataFim = dados.dataHoraFim() != null ? dados.dataHoraFim() : evento.getDataHoraFim();

        if (dados.dataHoraInicio() != null || dados.dataHoraFim() != null) {
            validarConflitoDeDatas(novaDataInicio, novaDataFim);
        }

        // Bloqueia a alteração parcial da data de início se o evento já começou
        if (dados.dataHoraInicio() != null && !evento.getDataHoraInicio().equals(dados.dataHoraInicio())) {
            if (evento.getDataHoraInicio().isBefore(LocalDateTime.now())) {
                throw new RegraDeNegocioException("Não é possível alterar a data de início de um evento que já começou.");
            }
            evento.setDataHoraInicio(dados.dataHoraInicio());
        }

        // Só regeocodifica quando algum campo do ENDERECO realmente mudou: assim um
        // PATCH que mexe apenas no preco nao gasta cota nem depende do Google.
        boolean enderecoAlterado = false;

        if (dados.rua() != null && !dados.rua().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.rua().equals(evento.getRua());
            evento.setRua(dados.rua());
        }
        if (dados.numero() != null && !dados.numero().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.numero().equals(evento.getNumero());
            evento.setNumero(dados.numero());
        }
        if (dados.bairro() != null && !dados.bairro().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.bairro().equals(evento.getBairro());
            evento.setBairro(dados.bairro());
        }
        // F29: cidade/UF/CEP tambem disparam a regeocodificacao quando mudam.
        if (dados.cidade() != null && !dados.cidade().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.cidade().equals(evento.getCidade());
            evento.setCidade(dados.cidade());
        }
        if (dados.uf() != null && !dados.uf().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.uf().equals(evento.getUf());
            evento.setUf(dados.uf());
        }
        if (dados.cep() != null && !dados.cep().isBlank()) {
            enderecoAlterado = enderecoAlterado || !dados.cep().equals(evento.getCep());
            evento.setCep(dados.cep());
        }

        if (dados.nome() != null && !dados.nome().isBlank()) evento.setNome(dados.nome());
        if (dados.descricao() != null && !dados.descricao().isBlank()) evento.setDescricao(dados.descricao());
        if (dados.preco() != null) evento.setPreco(dados.preco());
        if (dados.limiteParticipantes() != null) evento.setLimiteParticipantes(dados.limiteParticipantes());
        if (dados.complemento() != null) evento.setComplemento(dados.complemento());
        if (dados.dataHoraFim() != null) evento.setDataHoraFim(dados.dataHoraFim());
        // CLUBES: filtroCarro presente substitui o atual (vazio = aberto a todos); ausente mantem.
        if (dados.filtroCarro() != null) aplicarFiltroCarro(evento, dados.filtroCarro());

        // AVISO 7.9: PATCH multipart — com arquivos, as fotos sao substituidas;
        // sem arquivos, a lista de URLs do JSON continua valendo (compatibilidade).
        substituirFotosSeHouverArquivos(evento, arquivos, dados.urlFotoEvento(), idOrganizador);

        if (enderecoAlterado) {
            preencherCoordenadasDoEvento(evento);
        }

        Evento eventoAtualizado = repositorioEvento.save(evento);
        return mapearEntidadeParaResponse(eventoAtualizado);
    }

    @Transactional
    public EventoRespostaDTO alterarStatusEvento(UUID idEvento, StatusEvento novoStatus, UUID idOrganizador) {
        Evento evento = verificarPropriedadeDoEvento(idEvento, idOrganizador);

        evento.setStatus(novoStatus);
        Evento eventoAtualizado = repositorioEvento.save(evento);

        return mapearEntidadeParaResponse(eventoAtualizado);
    }

    @Transactional
    public void excluirEvento(UUID idEvento, UUID idOrganizador) {
        Evento evento = verificarPropriedadeDoEvento(idEvento, idOrganizador);
        // FOTOS: os arquivos do evento saem do storage depois do commit da exclusao.
        servicoArmazenamentoArquivo.excluirDepoisDoCommit(evento.getUrlFotoEvento());
        repositorioEvento.delete(evento);
    }

    // ========================================================
    // GEOLOCALIZACAO
    // ========================================================

    /**
     * Traduz o endereco digitado pelo organizador em coordenadas para o pino do mapa.
     * BLOQUEANTE: endereco nao encontrado -> EnderecoNaoEncontradoException (422);
     * servico de mapas fora/timeout/sem chave -> 503/504/502. Se voce preferir que o
     * evento seja salvo mesmo sem pino, envolva o corpo num try/catch e logue WARN
     * (as coordenadas ficam nulas e o evento aparece sem marcador ate ser editado).
     */
    private void preencherCoordenadasDoEvento(Evento evento) {
        String enderecoCompleto = montarEnderecoDoEvento(evento);

        LocalizacaoGeocodificadaDTO localizacao = servicoGeocodificacao.geocodificarEndereco(enderecoCompleto);

        evento.setLatitude(localizacao.latitude());
        evento.setLongitude(localizacao.longitude());

        log.info("Evento '{}' geocodificado: {} -> ({}, {})",
                evento.getNome(), enderecoCompleto, localizacao.latitude(), localizacao.longitude());
    }

    /**
     * F29: o endereco completo usado na geocodificacao passa a incluir cidade,
     * UF e CEP (melhor precisao do pino e base para calculo de proximidade).
     * O complemento fica de fora: "Apto 12" piora a precisao do geocodificador.
     */
    private String montarEnderecoDoEvento(Evento evento) {
        StringBuilder endereco = new StringBuilder()
                .append(evento.getRua())
                .append(", ")
                .append(evento.getNumero());

        if (evento.getBairro() != null && !evento.getBairro().isBlank()) {
            endereco.append(" - ").append(evento.getBairro());
        }

        if (evento.getCidade() != null && !evento.getCidade().isBlank()) {
            endereco.append(", ").append(evento.getCidade());
        }

        if (evento.getUf() != null && !evento.getUf().isBlank()) {
            endereco.append(" - ").append(evento.getUf());
        }

        if (evento.getCep() != null && !evento.getCep().isBlank()) {
            endereco.append(", CEP ").append(evento.getCep());
        }

        return endereco.toString();
    }

    // ========================================================
    // MÉTODOS AUXILIARES
    // ========================================================

    private Evento verificarPropriedadeDoEvento(UUID idEvento, UUID idOrganizador) {
        Evento evento = repositorioEvento.findById(idEvento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado no sistema."));

        if (!evento.getOrganizadorEvento().getId().equals(idOrganizador)) {
            throw new PerfilIncompativelException("Acesso Negado: Você não tem permissão para modificar um evento que pertence a outro organizador.");
        }
        return evento;
    }

    private void validarConflitoDeDatas(LocalDateTime inicio, LocalDateTime fim) {
        if (fim.isBefore(inicio) || fim.isEqual(inicio)) {
            throw new RegraDeNegocioException("A data/hora de término do evento não pode ser igual ou anterior à data de início.");
        }
    }

    private void mapearRegistroDtoParaEntidade(Evento evento, EventoRegistroDTO dados) {
        evento.setNome(dados.nome());
        evento.setDescricao(dados.descricao());
        evento.setPreco(dados.preco());
        evento.setLimiteParticipantes(dados.limiteParticipantes());
        evento.setRua(dados.rua());
        evento.setNumero(dados.numero());
        evento.setComplemento(dados.complemento());
        evento.setBairro(dados.bairro());
        evento.setCidade(dados.cidade());
        evento.setUf(dados.uf());
        evento.setCep(dados.cep());
        evento.setDataHoraInicio(dados.dataHoraInicio());
        evento.setDataHoraFim(dados.dataHoraFim());
        aplicarFiltroCarro(evento, dados.filtroCarro());
    }

    private void mapearPutDtoParaEntidade(Evento evento, EventoPutDTO dados) {
        evento.setNome(dados.nome());
        evento.setDescricao(dados.descricao());
        evento.setPreco(dados.preco());
        evento.setLimiteParticipantes(dados.limiteParticipantes());
        evento.setRua(dados.rua());
        evento.setNumero(dados.numero());
        evento.setComplemento(dados.complemento());
        evento.setBairro(dados.bairro());
        evento.setCidade(dados.cidade());
        evento.setUf(dados.uf());
        evento.setCep(dados.cep());
        evento.setDataHoraInicio(dados.dataHoraInicio());
        evento.setDataHoraFim(dados.dataHoraFim());
        if (dados.urlFotoEvento() != null) {
            evento.setUrlFotoEvento(dados.urlFotoEvento());
        }
        // CLUBES: PUT substitui o filtro inteiro; null/vazio = evento aberto a todos.
        aplicarFiltroCarro(evento, dados.filtroCarro());
    }

    /**
     * CLUBES: filtro com algum criterio -> cria ou substitui (no lugar) o filtro
     * do evento; sem criterio -> evento aberto a todos (o orphanRemoval apaga o
     * filtro anterior). Faixa invertida -> 422 (FiltroCarroMapper).
     */
    private void aplicarFiltroCarro(Evento evento, FiltroCarroDTO dto) {
        if (!FiltroCarroMapper.possuiAlgumCriterio(dto)) {
            evento.setFiltroCarro(null);
            return;
        }
        if (evento.getFiltroCarro() == null) {
            evento.setFiltroCarro(new FiltroCarro());
        }
        FiltroCarroMapper.preencher(evento.getFiltroCarro(), dto);
    }

    /**
     * AVISO 7.9: PUT/PATCH multipart substituem as fotos quando ha arquivos
     * (maximo em app.fotos.maximo). Sem arquivos, vale a lista de URLs vinda no JSON (ou as
     * fotos atuais, no PATCH).
     */
    private void substituirFotosSeHouverArquivos(Evento evento, List<MultipartFile> arquivos, List<String> urlsDoJson, UUID idOrganizador) {
        if (arquivos != null && !arquivos.isEmpty()) {
            validadorFotos.validarQuantidade((int) ValidadorFotos.contarArquivos(arquivos));

            List<String> urlsFotos = new ArrayList<>();
            for (MultipartFile arquivo : arquivos) {
                if (arquivo != null && !arquivo.isEmpty()) {
                    urlsFotos.add(servicoArmazenamentoArquivo.salvarArquivo(arquivo, "organizador", idOrganizador));
                }
            }
            servicoArmazenamentoArquivo.excluirSeTransacaoFalhar(urlsFotos);
            evento.setUrlFotoEvento(urlsFotos);
            return;
        }

        if (urlsDoJson != null) {
            validadorFotos.validarQuantidade(urlsDoJson.size());
            evento.setUrlFotoEvento(urlsDoJson);
        }
    }

    private EventoRespostaDTO mapearEntidadeParaResponse(Evento evento) {
        return mapearEntidadeParaResponse(evento, FiltroCarroMapper.paraDTO(evento.getFiltroCarro()));
    }

    private EventoRespostaDTO mapearEntidadeParaResponse(Evento evento, FiltroCarroDTO filtroCarro) {
        return new EventoRespostaDTO(
                evento.getId(),
                evento.getNome(),
                evento.getPreco(),
                evento.getDescricao(),
                evento.getLimiteParticipantes(),
                evento.getRua(),
                evento.getNumero(),
                evento.getComplemento(),
                evento.getBairro(),
                evento.getCidade(),
                evento.getUf(),
                evento.getCep(),
                evento.getLatitude(),
                evento.getLongitude(),
                evento.getStatus(),
                evento.getOrganizadorEvento().getNome(),
                evento.getDataHoraInicio(),
                evento.getDataHoraFim(),
                evento.getUrlFotoEvento() != null ? List.copyOf(evento.getUrlFotoEvento()) : List.of(),
                filtroCarro
        );
    }
}