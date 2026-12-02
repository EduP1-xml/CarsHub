package carshub.com.br.backend.models.dtos.fotos;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * FOTOS: parte "dados" do PUT .../{id}/fotos (carro, evento e clube).
 *
 * "fotos" e a lista FINAL, na ordem desejada (posicao 0 = capa). Cada item e:
 *   - a URL de uma foto que JA pertence a entidade (mantida/reordenada), ou
 *   - "novo:N", o N-esimo arquivo da parte "arquivos" (foto nova).
 * Foto atual que nao aparece na lista e removida (e apagada do storage).
 * Ex.: trocar so a 2a foto = ["url-1", "novo:0", "url-3"].
 * Lista vazia remove todas as fotos.
 */
public record ListaFotosDTO(
        @NotNull(message = "Informe a lista de fotos.") List<String> fotos
) {}
