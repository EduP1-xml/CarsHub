package carshub.com.br.backend.exceptions;

/**
 * FOTOS: o envio passou de um limite de tamanho da aplicacao (foto, soma das
 * fotos ou dados da requisicao). Vira 413 no GlobalException.
 */
public class TamanhoExcedidoException extends RuntimeException {
    public TamanhoExcedidoException(String message) {
        super(message);
    }
}
