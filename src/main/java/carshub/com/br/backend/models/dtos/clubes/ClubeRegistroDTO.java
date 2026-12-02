package carshub.com.br.backend.models.dtos.clubes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Criacao (POST, parte "dados" do multipart) e edicao (PUT, JSON) do clube.
 * FOTOS: sem URLs aqui — na criacao vao como arquivos (na ordem; a 1a e a capa)
 * e na edicao pelo endpoint proprio PUT .../{idClube}/fotos.
 */
public record ClubeRegistroDTO(
        @NotBlank(message = "O nome do clube é obrigatório")
        @Size(max = 50, message = "O nome do clube não pode exceder 50 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição do clube não pode exceder 500 caracteres")
        String descricao,

        @NotNull(message = "O gosto do clube (filtro de carros) é obrigatório")
        @Valid
        FiltroCarroDTO filtro
) {}
