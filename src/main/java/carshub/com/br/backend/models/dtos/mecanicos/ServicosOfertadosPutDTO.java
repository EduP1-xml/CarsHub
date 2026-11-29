package carshub.com.br.backend.models.dtos.mecanicos;

import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Corpo da simulacao e do PUT de /mecanicos/servicos-ofertados. */
public record ServicosOfertadosPutDTO(
        @NotEmpty(message = "A lista de serviços ofertados não pode ser vazia") List<ServicosOfertados> servicosOfertados
) {}
