package carshub.com.br.backend.repositories;

import carshub.com.br.backend.models.entities.Mecanico;
import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MecanicoRepository extends JpaRepository<Mecanico, UUID> {

    /**
     * Mecanicos ATIVOS que ofertam TODOS os servicos informados.
     *
     * O HAVING e o que garante "todos": quem tem apenas um dos servicos soma
     * menos que o total e fica de fora. E a base da elegibilidade decidida na
     * criacao da solicitacao.
     */
    @Query("""
            SELECT m
              FROM Mecanico m JOIN m.servicos s
             WHERE m.ativo = true
               AND s IN :servicos
             GROUP BY m
            HAVING COUNT(DISTINCT s) = :quantidadeServicos
            """)
    List<Mecanico> buscarCompativeisComTodos(@Param("servicos") Collection<ServicosOfertados> servicos,
                                             @Param("quantidadeServicos") long quantidadeServicos);

    /**
     * Trava pessimista (SELECT ... FOR UPDATE) na linha do mecanico, ate o fim da
     * transacao. Serializa as operacoes que dependem do estado dele: troca de
     * servicos ofertados, envio de proposta e aceite de proposta pelo colecionador.
     * Todas travam o mecanico ANTES de tocar nos chamados (mesma ordem = sem deadlock).
     *
     * Tempo de espera: o padrao do MySQL (innodb_lock_wait_timeout = 50 s). A trava
     * e liberada assim que a transacao que a detem termina (commit/rollback); os 50 s
     * sao so o teto de espera, que estoura com erro 1205 (vira 409 no GlobalException).
     * Nao ha hint de timeout: no MySQL o Hibernate 7 ignora "jakarta.persistence.lock.timeout"
     * positivo (MySQLLockingSupport devolve LockTimeoutType.NONE).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Mecanico m WHERE m.id = :id")
    Optional<Mecanico> travarPorId(@Param("id") UUID id);
}
