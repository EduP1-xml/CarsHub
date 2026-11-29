package carshub.com.br.backend.models.dtos.mecanicos;

import carshub.com.br.backend.models.enums.mecanicos.ServicosOfertados;

import java.util.List;

/**
 * Impacto da troca de servicos ofertados nos chamados abertos (SOLICITADO/PROPOSTA):
 * na simulacao e a previsao; no PUT e o resultado real.
 *
 * chamadosRemovidos   -> chamados que o mecanico deixa de ver (pedem servico desmarcado);
 * chamadosAdicionados -> chamados que passa a ver (todos os servicos pedidos estao na lista nova);
 * propostasRetiradas  -> propostas dele aguardando resposta nos chamados removidos (voltam para a rede).
 */
public record ImpactoServicosOfertadosDTO(
        List<ServicosOfertados> servicosOfertados,
        int chamadosRemovidos,
        int chamadosAdicionados,
        int propostasRetiradas
) {}
