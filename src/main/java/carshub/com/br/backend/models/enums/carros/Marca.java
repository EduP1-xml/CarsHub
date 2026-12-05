package carshub.com.br.backend.models.enums.carros;

import java.util.Arrays;
import java.util.List;

/**
 * Marcas de carro do CarsHub: lista FECHADA para escolha (no cadastro do carro
 * e nos filtros de clube/evento), como no filtro da OLX.
 *
 * O banco e o JSON guardam o NOME da constante; o rotulo e so o texto exibido.
 * Espelho no frontend: Frontend/src/utils/catalogoCarro.ts — o teste
 * CatalogoCarroEspelhoTest falha se os dois lados divergirem.
 *
 * Nova marca: acrescente a constante aqui (em ordem alfabetica, antes de OUTRA),
 * os modelos dela em Modelo e o mesmo no espelho. Nunca renomeie nem remova uma
 * constante em uso: o valor gravado no banco deixaria de ser lido.
 *
 * Base da lista: Tabela FIPE (todas as marcas e modelos de carro, dez/2026),
 * mais clássicos nacionais fora da FIPE (DKW-Vemag, Simca, Willys, Puma...).
 *
 * OUTRA: carro de marca fora da lista (aceita so o modelo Modelo.OUTRO).
 */
public enum Marca {
    ACURA("Acura"),
    AGRALE("Agrale"),
    ALFA_ROMEO("Alfa Romeo"),
    AM_GENERAL("AM General"),
    ARROW("Arrow"),
    ASIA_MOTORS("Asia Motors"),
    ASTON_MARTIN("Aston Martin"),
    AUDI("Audi"),
    BABY("Baby"),
    BAIC("BAIC"),
    BENTLEY("Bentley"),
    BMW("BMW"),
    BRM("BRM"),
    BUGATTI("Bugatti"),
    BUGRE("Bugre"),
    BYD("BYD"),
    CAB_MOTORS("CAB Motors"),
    CADILLAC("Cadillac"),
    CAOA_CHERY("Caoa Chery"),
    CBT("CBT"),
    CHANGAN("Changan"),
    CHEVROLET("Chevrolet"),
    CHRYSLER("Chrysler"),
    CITROEN("Citroën"),
    CROSS_LANDER("Cross Lander"),
    D2D_MOTORS("D2D Motors"),
    DAEWOO("Daewoo"),
    DAIHATSU("Daihatsu"),
    DENZA("Denza"),
    DFSK("DFSK"),
    DKW_VEMAG("DKW-Vemag"),
    DODGE("Dodge"),
    EFFA("Effa"),
    ENGESA("Engesa"),
    ENVEMO("Envemo"),
    FERRARI("Ferrari"),
    FEVER("Fever"),
    FIAT("Fiat"),
    FIBRAVAN("Fibravan"),
    FORD("Ford"),
    FOTON("Foton"),
    FYBER("Fyber"),
    GAC("GAC"),
    GEELY("Geely"),
    GURGEL("Gurgel"),
    GWM("GWM"),
    HAFEI("Hafei"),
    HITECH_ELECTRIC("Hitech Electric"),
    HONDA("Honda"),
    HYUNDAI("Hyundai"),
    ISUZU("Isuzu"),
    IVECO("Iveco"),
    JAC("JAC"),
    JAECOO("Jaecoo"),
    JAGUAR("Jaguar"),
    JEEP("Jeep"),
    JETOUR("Jetour"),
    JINBEI("Jinbei"),
    JPX("JPX"),
    KIA("Kia"),
    LADA("Lada"),
    LAMBORGHINI("Lamborghini"),
    LAND_ROVER("Land Rover"),
    LEAPMOTOR("Leapmotor"),
    LEXUS("Lexus"),
    LIFAN("Lifan"),
    LOBINI("Lobini"),
    LOTUS("Lotus"),
    MAHINDRA("Mahindra"),
    MASERATI("Maserati"),
    MATRA("Matra"),
    MAZDA("Mazda"),
    MCLAREN("McLaren"),
    MERCEDES_BENZ("Mercedes-Benz"),
    MERCURY("Mercury"),
    MG("MG"),
    MINI("Mini"),
    MITSUBISHI("Mitsubishi"),
    MIURA("Miura"),
    NETA("Neta"),
    NISSAN("Nissan"),
    OMODA("Omoda"),
    PEUGEOT("Peugeot"),
    PLYMOUTH("Plymouth"),
    PONTIAC("Pontiac"),
    PORSCHE("Porsche"),
    PUMA("Puma"),
    RAM("RAM"),
    RELY("Rely"),
    RENAULT("Renault"),
    ROLLS_ROYCE("Rolls-Royce"),
    ROVER("Rover"),
    SAAB("Saab"),
    SATURN("Saturn"),
    SEAT("Seat"),
    SERES("Seres"),
    SHINERAY("Shineray"),
    SIMCA("Simca"),
    SMART("Smart"),
    SSANGYONG("SsangYong"),
    SUBARU("Subaru"),
    SUZUKI("Suzuki"),
    TAC("TAC"),
    TESLA("Tesla"),
    TOYOTA("Toyota"),
    TROLLER("Troller"),
    VOLKSWAGEN("Volkswagen"),
    VOLVO("Volvo"),
    WAKE("Wake"),
    WALK("Walk"),
    WILLYS("Willys"),
    ZEEKR("Zeekr"),
    OUTRA("Outra marca");

    private final String rotulo;

    Marca(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Texto exibido ao usuario ("Volkswagen", "Mercedes-Benz"). */
    public String getRotulo() {
        return rotulo;
    }

    /** Modelos da lista desta marca, na ordem do enum (o Modelo.OUTRO vale para todas e nao entra). */
    public List<Modelo> modelos() {
        return Arrays.stream(Modelo.values()).filter(modelo -> modelo.getMarca() == this).toList();
    }
}
