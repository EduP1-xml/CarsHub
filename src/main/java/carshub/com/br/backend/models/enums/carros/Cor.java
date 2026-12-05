package carshub.com.br.backend.models.enums.carros;

/**
 * Cores de carro do CarsHub: lista FECHADA para escolha (no cadastro do carro
 * e nos filtros de clube/evento). O banco e o JSON guardam o NOME da constante;
 * o rotulo e so o texto exibido. Espelho no frontend:
 * Frontend/src/utils/catalogoCarro.ts (conferido pelo CatalogoCarroEspelhoTest).
 *
 * OUTRA: cor fora da lista.
 */
public enum Cor {
    AMARELO("Amarelo"),
    AZUL("Azul"),
    BEGE("Bege"),
    BRANCO("Branco"),
    BRONZE("Bronze"),
    CINZA("Cinza"),
    DOURADO("Dourado"),
    GRAFITE("Grafite"),
    LARANJA("Laranja"),
    MARROM("Marrom"),
    PRATA("Prata"),
    PRETO("Preto"),
    ROSA("Rosa"),
    ROXO("Roxo"),
    VERDE("Verde"),
    VERMELHO("Vermelho"),
    VINHO("Vinho"),
    OUTRA("Outra cor");

    private final String rotulo;

    Cor(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Texto exibido ao usuario ("Prata", "Outra cor"). */
    public String getRotulo() {
        return rotulo;
    }
}
