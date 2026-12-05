package carshub.com.br.backend.models.dtos.carros;

import carshub.com.br.backend.models.enums.carros.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Dados do carro no POST (parte "dados" do multipart) e no PUT (JSON).
 * FOTOS: nao ha campo de URL de foto — no cadastro as fotos chegam como
 * arquivos (parte "arquivos", na ordem; a primeira e a capa) e na edicao
 * pelo endpoint proprio PUT .../{idCarro}/fotos. Nenhuma URL externa entra.
 */
public record CarroRegistroDTO(
        @NotNull(message = "A marca é obrigatória") Marca marca,
        /** Modelo da marca escolhida (ou OUTRO); outra combinacao -> 422 no CarroService. */
        @NotNull(message = "O modelo é obrigatório") Modelo modelo,
        @NotNull TipoCarroceria carroceria,
        @NotNull @Min(1886) Integer ano,
        @NotNull(message = "A cor é obrigatória") Cor cor,
        @NotNull @Min(1) @Max(16) Integer quantidadeCilindros,
        @NotNull TipoMotor motor,
        @NotNull @DecimalMin("0.049") @DecimalMax("15.000") BigDecimal litragemMotor,
        @NotNull TipoInjecao injecao,
        @NotNull TipoAlimentacao alimentacao,
        @NotNull TipoCombustivel combustivel,
        @NotNull TipoCambio cambio,
        @NotNull TipoTracao tracao,
        @NotNull TipoSuspensao suspensao,
        @NotNull TipoFreio freio,
        @NotNull TipoDirecao direcao,
        @NotNull TipoRoda roda,
        @NotNull @Min(8) @Max(32) Integer aro,
        @NotNull @Min(1) @Max(5) Integer numeroPortas,
        @NotNull @Min(1) @Max(50) Integer numeroAssentos,
        @NotNull TipoMaterialRevestimentoInterno materialRevestimentoInterno,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{7}$") String placa,
        @NotNull Boolean vidrosEletricos,
        @NotNull Boolean som,
        @NotNull Boolean arCondicionado,
        @NotNull Boolean tetoSolar
) {}