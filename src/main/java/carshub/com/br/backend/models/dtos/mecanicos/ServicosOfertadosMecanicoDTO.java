package carshub.com.br.backend.models.dtos.mecanicos;

import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;

import java.util.List;

/**
 * GET /mecanicos/servicos-ofertados: lista atual + se ha servico em andamento
 * (PENDENTE/CHEGOU), caso em que a alteracao fica bloqueada.
 */
public record ServicosOfertadosMecanicoDTO(
        List<ServicosOfertados> servicosOfertados,
        boolean possuiServicoAtivo
) {}
