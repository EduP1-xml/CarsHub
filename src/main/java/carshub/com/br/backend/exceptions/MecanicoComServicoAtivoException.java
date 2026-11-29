package carshub.com.br.backend.exceptions;

/**
 * O mecanico tentou alterar os servicos ofertados com servico em andamento
 * (PENDENTE ou CHEGOU). Vira 409 — o front abre o pop-up de bloqueio.
 */
public class MecanicoComServicoAtivoException extends RuntimeException {
    public MecanicoComServicoAtivoException(String message) {
        super(message);
    }
}
