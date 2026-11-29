package carshub.com.br.backend.repositories.servicos;

import carshub.com.br.backend.models.entities.Mecanico;
import carshub.com.br.backend.models.entities.servicos.ServicoMecanico;
import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;
import carshub.com.br.backend.models.enums.servicos.StatusServico;
import carshub.com.br.backend.utils.DistanciaGeografica;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ServicoMecanicoRepository extends JpaRepository<ServicoMecanico, UUID> {

    // ==================================================================
    // LEITURAS
    // ==================================================================

    // Versoes em List alimentam o painel CONSOLIDADO do
    // colecionador (mescla mecanico + guincho em Java); as versoes em Page<T>
    // sao a paginacao NATIVA usada pelas rotas proprias de cada painel.

    List<ServicoMecanico> findAllByEntusiasta_IdOrderByDataHoraSolicitacaoDesc(UUID idEntusiasta);

    List<ServicoMecanico> findAllByEntusiasta_IdAndStatusNotOrderByDataHoraSolicitacaoDesc(UUID idEntusiasta, StatusServico status);

    Page<ServicoMecanico> findAllByEntusiasta_IdOrderByDataHoraSolicitacaoDesc(UUID idEntusiasta, Pageable pageable);

    Page<ServicoMecanico> findAllByEntusiasta_IdAndStatusNotOrderByDataHoraSolicitacaoDesc(UUID idEntusiasta, StatusServico status, Pageable pageable);

    Page<ServicoMecanico> findAllByMecanico_IdOrderByDataHoraSolicitacaoDesc(UUID idMecanico, Pageable pageable);

    /**
     * F37: fila de trabalho do mecanico ordenada por prioridade de status —
     * aceitas (PENDENTE), em andamento (CHEGOU), propostas enviadas (PROPOSTA)
     * e finalizadas (FINALIZADO) — e, dentro de cada grupo, do mais recente
     * para o mais antigo. A ordenacao fica no SQL para preservar a paginacao.
     */
    @Query("""
            SELECT s FROM ServicoMecanico s
             WHERE s.mecanico.id = :idMecanico
             ORDER BY CASE s.status
                        WHEN carshub.com.br.backend.models.enums.servicos.StatusServico.PENDENTE THEN 0
                        WHEN carshub.com.br.backend.models.enums.servicos.StatusServico.CHEGOU THEN 1
                        WHEN carshub.com.br.backend.models.enums.servicos.StatusServico.PROPOSTA THEN 2
                        WHEN carshub.com.br.backend.models.enums.servicos.StatusServico.FINALIZADO THEN 3
                        ELSE 4
                      END,
                      s.dataHoraSolicitacao DESC
            """)
    Page<ServicoMecanico> listarFilaDeTrabalhoPorPrioridade(@Param("idMecanico") UUID idMecanico, Pageable pageable);

    Page<ServicoMecanico> findAllByCarro_IdAndStatusOrderByDataHoraFinalizacaoDesc(UUID idCarro, StatusServico status, Pageable pageable);

    /**
     * Usada pela SolicitacaoExpiradaTask: remocao ENTIDADE POR ENTIDADE (o DELETE
     * em massa nao limpa a @ElementCollection de servicos).
     */
    List<ServicoMecanico> findAllByStatusAndDataHoraSolicitacaoBefore(StatusServico status, LocalDateTime limite);

    /** Cota de servicos ativos do prestador (no maximo 2). */
    long countByMecanico_IdAndStatusIn(UUID idMecanico, Collection<StatusServico> status);

    boolean existsByChaveIdempotencia(String chaveIdempotencia);

    /**
     * API TIPADA do painel: recebe o enum de status e a caixa de coordenadas.
     * A conversao para texto acontece AQUI, sempre a partir do proprio valor
     * (StatusServico.name() e o WKT gerado pelo DistanciaGeografica) — nunca de um
     * literal. Se o enum for renomeado no futuro, a compilacao aponta esta linha.
     * Motivo de o metodo anotado receber String: em consulta NATIVA o Hibernate nao
     * tem o contexto de @Enumerated(STRING) da entidade e tende a enviar o enum como
     * numero, e o MySQL compara coluna ENUM por POSICAO. Evitamos a questao.
     */
    default List<UUID> buscarIdsDisponiveisNaRegiao(StatusServico status,
                                                    DistanciaGeografica.CaixaCoordenadas caixa) {
        return buscarIdsDisponiveisNaRegiaoNativo(status.name(), DistanciaGeografica.envelopeWkt(caixa))
                .stream()
                .map(UUID::fromString)
                .toList();
    }

    /**
     * Candidatos do painel pelo INDICE ESPACIAL: chamados naquele status cuja
     * localizacao esta dentro do retangulo. Devolve apenas os IDs (em texto), porque
     * a coluna POINT nao esta mapeada na entidade.
     */
    @Query(value = """
            SELECT BIN_TO_UUID(s.id_ServicoMecanico)
              FROM ServicoMecanico s
             WHERE s.status_ServicoMecanico = :status
               AND ST_Within(s.localizacao_ServicoMecanico, ST_GeomFromText(:envelope))
            """, nativeQuery = true)
    List<String> buscarIdsDisponiveisNaRegiaoNativo(@Param("status") String status,
                                                    @Param("envelope") String envelope);

    /**
     * Entidades dos IDs candidatos, restritas aos chamados em que o mecanico esta na
     * lista de ELEGIVEIS.
     * A comparacao do UUID fica aqui, em JPQL, para o Hibernate converter o
     * identificador para BINARY(16) pelo mapeamento da entidade — em SQL nativo isso
     * dependeria de UUID_TO_BIN e da ordem dos bytes.
     */
    @Query("""
            SELECT s FROM ServicoMecanico s
              JOIN s.mecanicosElegiveis m
             WHERE m.id = :idMecanico
               AND s.id IN (:ids)
            """)
    List<ServicoMecanico> buscarPorIdsElegiveis(@Param("ids") Collection<UUID> ids,
                                                @Param("idMecanico") UUID idMecanico);

    /**
     * carga ativa por mecanico (PENDENTE/CHEGOU) levantada em UMA
     * consulta para as listagens, evitando 1 count por chamado (N+1). O par
     * (id, contagem) e montado em Map pelo service.
     */
    @Query("""
            SELECT a.mecanico.id, COUNT(a)
              FROM ServicoMecanico a
             WHERE a.mecanico.id IN :ids
               AND a.status IN :statuses
             GROUP BY a.mecanico.id
            """)
    List<Object[]> contarAtivosPorMecanico(@Param("ids") Collection<UUID> ids,
                                           @Param("statuses") Collection<StatusServico> statuses);

    /**
     * AJUSTE 1.1c: contagem de elegiveis em UMA consulta (GROUP BY). A colecao
     * mecanicosElegiveis so entrava no DTO por .size() — contar no banco evita
     * hidratar entidades Mecanico inteiras em cada listagem.
     */
    @Query("""
            SELECT s.id, COUNT(m)
              FROM ServicoMecanico s
              JOIN s.mecanicosElegiveis m
             WHERE s.id IN :ids
             GROUP BY s.id
            """)
    List<Object[]> contarElegiveisPorServico(@Param("ids") Collection<UUID> ids);

    /**
     * MATCH (M4): mecanicos da lista de ELEGIVEIS gravada na criacao, menos os
     * que estao com a cota cheia (2 ativos) — quem nao pode receber proposta nem
     * aparece para o colecionador.
     */
    @Query("""
            SELECT m FROM ServicoMecanico s
              JOIN s.mecanicosElegiveis m
             WHERE s.id = :idServico
               AND m.ativo = true
               AND (SELECT COUNT(a) FROM ServicoMecanico a
                     WHERE a.mecanico = m
                       AND a.status IN :statusAtivos) < :maximoAtivos
            """)
    List<Mecanico> buscarElegiveisComCotaDisponivel(@Param("idServico") UUID idServico,
                                                    @Param("statusAtivos") Collection<StatusServico> statusAtivos,
                                                    @Param("maximoAtivos") long maximoAtivos);

    // ==================================================================
    // TRANSICOES CRITICAS (guardas atomicas)
    // ==================================================================

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.mecanico = :mecanico,
                   s.valorProposto = :valorProposto,
                   s.latitudeAtualMecanico = :latitude,
                   s.longitudeAtualMecanico = :longitude,
                   s.dataHoraProposta = :dataHoraProposta,
                   s.status = :statusNovo,
                   s.quantidadePropostas = s.quantidadePropostas + 1
             WHERE s.id = :idServico
               AND s.status = :statusEsperado
               AND s.quantidadePropostas < :maximoPropostas
            """)
    int registrarProposta(@Param("idServico") UUID idServico,
                          @Param("mecanico") Mecanico mecanico,
                          @Param("valorProposto") BigDecimal valorProposto,
                          @Param("latitude") Double latitude,
                          @Param("longitude") Double longitude,
                          @Param("dataHoraProposta") LocalDateTime dataHoraProposta,
                          @Param("statusNovo") StatusServico statusNovo,
                          @Param("statusEsperado") StatusServico statusEsperado,
                          @Param("maximoPropostas") int maximoPropostas);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.mecanico = null,
                   s.valorProposto = null,
                   s.latitudeAtualMecanico = null,
                   s.longitudeAtualMecanico = null,
                   s.dataHoraProposta = null,
                   s.status = :statusNovo
             WHERE s.id = :idServico
               AND s.status = :statusEsperado
            """)
    int devolverParaRede(@Param("idServico") UUID idServico,
                         @Param("statusNovo") StatusServico statusNovo,
                         @Param("statusEsperado") StatusServico statusEsperado);

    /**
     * Libera de uma vez TODAS as propostas abertas do mecanico (usado quando ele
     * atinge a cota de 2 servicos ativos).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.mecanico = null,
                   s.valorProposto = null,
                   s.latitudeAtualMecanico = null,
                   s.longitudeAtualMecanico = null,
                   s.dataHoraProposta = null,
                   s.status = :statusNovo
             WHERE s.mecanico = :mecanico
               AND s.status = :statusEsperado
            """)
    int liberarPropostasDoMecanico(@Param("mecanico") Mecanico mecanico,
                                   @Param("statusNovo") StatusServico statusNovo,
                                   @Param("statusEsperado") StatusServico statusEsperado);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.status = :statusNovo,
                   s.dataHoraPendente = :dataHoraPendente
             WHERE s.id = :idServico
               AND s.status = :statusEsperado
               AND s.mecanico = :mecanico
            """)
    int aceitarProposta(@Param("idServico") UUID idServico,
                        @Param("mecanico") Mecanico mecanico,
                        @Param("dataHoraPendente") LocalDateTime dataHoraPendente,
                        @Param("statusNovo") StatusServico statusNovo,
                        @Param("statusEsperado") StatusServico statusEsperado);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.status = :statusChegou,
                   s.dataHoraChegou = :dataHoraChegou
             WHERE s.id = :idServico
               AND s.status = :statusPendente
               AND s.confirmacaoChegadaEntusiasta = true
               AND s.confirmacaoChegadaMecanico = true
            """)
    int marcarChegou(@Param("idServico") UUID idServico,
                     @Param("dataHoraChegou") LocalDateTime dataHoraChegou,
                     @Param("statusChegou") StatusServico statusChegou,
                     @Param("statusPendente") StatusServico statusPendente);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.status = :statusFinalizado,
                   s.dataHoraFinalizacao = :dataHoraFinalizacao,
                   s.chaveIdempotencia = null
             WHERE s.id = :idServico
               AND s.status = :statusChegou
               AND s.confirmacaoConclusaoEntusiasta = true
               AND s.confirmacaoConclusaoMecanico = true
            """)
    int finalizarSeAmbosConfirmaram(@Param("idServico") UUID idServico,
                                    @Param("dataHoraFinalizacao") LocalDateTime dataHoraFinalizacao,
                                    @Param("statusFinalizado") StatusServico statusFinalizado,
                                    @Param("statusChegou") StatusServico statusChegou);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.mecanico = null,
                   s.valorProposto = null,
                   s.latitudeAtualMecanico = null,
                   s.longitudeAtualMecanico = null,
                   s.dataHoraProposta = null,
                   s.status = :statusNovo
             WHERE s.status = :statusEsperado
               AND s.dataHoraProposta < :limite
            """)
    int liberarPropostasExpiradas(@Param("limite") LocalDateTime limite,
                                  @Param("statusNovo") StatusServico statusNovo,
                                  @Param("statusEsperado") StatusServico statusEsperado);

    /**
     * SPRINT 6 (11.11 — LGPD): anonimiza os COMENTARIOS de avaliacao (texto
     * livre do titular) dos servicos FINALIZADOS ha mais tempo que a retencao
     * configurada (app.lgpd.dias-retencao-comentarios-servicos). As notas
     * (agregados de reputacao) e as evidencias permanecem — a anonimizacao de
     * fotos/coordenadas esta definida na politica e depende de migrations
     * (colunas NOT NULL — handoff 4.1).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ServicoMecanico s
               SET s.comentarioAvaliacaoEntusiasta = null,
                   s.comentarioAvaliacaoMecanico = null
             WHERE s.status = :statusFinalizado
               AND s.dataHoraFinalizacao < :limite
               AND (s.comentarioAvaliacaoEntusiasta IS NOT NULL
                    OR s.comentarioAvaliacaoMecanico IS NOT NULL)
            """)
    int anonimizarComentariosFinalizados(@Param("limite") LocalDateTime limite,
                                         @Param("statusFinalizado") StatusServico statusFinalizado);

    // ==================================================================
    // TROCA DE SERVICOS OFERTADOS PELO MECANICO
    // ==================================================================

    /**
     * Chamados abertos em que o mecanico ESTA na lista de elegiveis mas que pedem
     * algum servico fora da nova lista dele: ele deixa de cobri-los.
     */
    @Query("""
            SELECT s FROM ServicoMecanico s
              JOIN s.mecanicosElegiveis m
             WHERE m.id = :idMecanico
               AND s.status IN :statuses
               AND EXISTS (SELECT 1 FROM ServicoMecanico s2 JOIN s2.servicos x
                            WHERE s2 = s AND x NOT IN :novosServicos)
            """)
    List<ServicoMecanico> buscarAbertosElegiveisNaoCobertos(@Param("idMecanico") UUID idMecanico,
                                                            @Param("statuses") Collection<StatusServico> statuses,
                                                            @Param("novosServicos") Collection<ServicosOfertados> novosServicos);

    /**
     * Chamados abertos em que o mecanico NAO esta na lista de elegiveis e cujos
     * servicos pedidos estao TODOS na nova lista dele: ele passa a cobri-los.
     */
    @Query("""
            SELECT s FROM ServicoMecanico s
             WHERE s.status IN :statuses
               AND NOT EXISTS (SELECT 1 FROM ServicoMecanico s2 JOIN s2.mecanicosElegiveis m
                                WHERE s2 = s AND m.id = :idMecanico)
               AND NOT EXISTS (SELECT 1 FROM ServicoMecanico s3 JOIN s3.servicos x
                                WHERE s3 = s AND x NOT IN :novosServicos)
            """)
    List<ServicoMecanico> buscarAbertosNaoElegiveisCobertos(@Param("idMecanico") UUID idMecanico,
                                                            @Param("statuses") Collection<StatusServico> statuses,
                                                            @Param("novosServicos") Collection<ServicosOfertados> novosServicos);
}
