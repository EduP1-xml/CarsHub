package carshub.com.br.backend.models.dtos.perfis.puts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilMecanicoPutDTO(
        @NotBlank(message = "O nome é obrigatório") @Size(max = 100) String nome,
        @NotBlank(message = "O telefone é obrigatório") @Size(max = 17) String telefone
) {
}