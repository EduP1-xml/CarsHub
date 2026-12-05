package carshub.com.br.backend.models.dtos.carros;

import carshub.com.br.backend.models.enums.carros.*;
import java.math.BigDecimal;

/**
 * PATCH (JSON) so dos dados do carro. FOTOS: editadas pelo endpoint proprio
 * PUT .../{idCarro}/fotos (dados e fotos sao independentes na edicao).
 */
public record CarroPatchDTO(
        Marca marca,
        /** Conferido contra a marca final (a enviada ou a atual): fora dela -> 422. */
        Modelo modelo,
        TipoCarroceria carroceria,
        Integer ano,
        Cor cor,
        Integer quantidadeCilindros,
        TipoMotor motor,
        BigDecimal litragemMotor,
        TipoInjecao injecao,
        TipoAlimentacao alimentacao,
        TipoCombustivel combustivel,
        TipoCambio cambio,
        TipoTracao tracao,
        TipoSuspensao suspensao,
        TipoFreio freio,
        TipoDirecao direcao,
        TipoRoda roda,
        Integer aro,
        Integer numeroPortas,
        Integer numeroAssentos,
        TipoMaterialRevestimentoInterno materialRevestimentoInterno,
        String placa,
        Boolean vidrosEletricos,
        Boolean som,
        Boolean arCondicionado,
        Boolean tetoSolar
) {}
