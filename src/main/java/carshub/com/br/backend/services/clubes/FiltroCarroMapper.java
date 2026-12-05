package carshub.com.br.backend.services.clubes;

import carshub.com.br.backend.exceptions.RegraDeNegocioException;
import carshub.com.br.backend.models.dtos.clubes.FiltroCarroDTO;
import carshub.com.br.backend.models.entities.FiltroCarro;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Conversao FiltroCarroDTO <-> FiltroCarro.
 *
 * Marca, modelo e cor sao enums (listas Marca, Modelo e Cor), como as demais
 * caracteristicas: o proprio Set descarta repeticoes.
 *
 * Erros de regra -> RegraDeNegocioException (422):
 *   - faixa invertida (min > max);
 *   - modelo de uma marca que nao esta entre as marcas marcadas (com o criterio
 *     AND, esse modelo nunca seria atendido). Sem marcas marcadas, qualquer
 *     modelo vale; o Modelo.OUTRO vale para todas as marcas.
 */
public final class FiltroCarroMapper {

    private FiltroCarroMapper() {
        // utilitario estatico
    }

    /** Novo FiltroCarro a partir do DTO (null -> filtro vazio). */
    public static FiltroCarro novo(FiltroCarroDTO dto) {
        FiltroCarro filtro = new FiltroCarro();
        preencher(filtro, dto);
        return filtro;
    }

    /** Substitui o conteudo inteiro do filtro pelo do DTO (null -> esvazia). */
    public static void preencher(FiltroCarro filtro, FiltroCarroDTO dto) {
        FiltroCarroDTO dados = dto != null ? dto : vazio();

        validarFaixa("ano", dados.anoMin(), dados.anoMax());
        validarFaixa("quantidade de cilindros", dados.quantidadeCilindrosMin(), dados.quantidadeCilindrosMax());
        validarFaixa("litragem do motor", dados.litragemMotorMin(), dados.litragemMotorMax());
        validarFaixa("aro", dados.aroMin(), dados.aroMax());
        validarFaixa("número de portas", dados.numeroPortasMin(), dados.numeroPortasMax());
        validarFaixa("número de assentos", dados.numeroAssentosMin(), dados.numeroAssentosMax());

        validarModelosDasMarcas(dados.marcas(), dados.modelos());

        substituir(filtro.getMarcas(), dados.marcas());
        substituir(filtro.getModelos(), dados.modelos());
        substituir(filtro.getCores(), dados.cores());

        substituir(filtro.getCarrocerias(), dados.carrocerias());
        substituir(filtro.getMotores(), dados.motores());
        substituir(filtro.getInjecoes(), dados.injecoes());
        substituir(filtro.getAlimentacoes(), dados.alimentacoes());
        substituir(filtro.getCombustiveis(), dados.combustiveis());
        substituir(filtro.getCambios(), dados.cambios());
        substituir(filtro.getTracoes(), dados.tracoes());
        substituir(filtro.getSuspensoes(), dados.suspensoes());
        substituir(filtro.getFreios(), dados.freios());
        substituir(filtro.getDirecoes(), dados.direcoes());
        substituir(filtro.getRodas(), dados.rodas());
        substituir(filtro.getMateriaisRevestimentoInterno(), dados.materiaisRevestimentoInterno());

        filtro.setAnoMin(dados.anoMin());
        filtro.setAnoMax(dados.anoMax());
        filtro.setQuantidadeCilindrosMin(dados.quantidadeCilindrosMin());
        filtro.setQuantidadeCilindrosMax(dados.quantidadeCilindrosMax());
        filtro.setLitragemMotorMin(dados.litragemMotorMin());
        filtro.setLitragemMotorMax(dados.litragemMotorMax());
        filtro.setAroMin(dados.aroMin());
        filtro.setAroMax(dados.aroMax());
        filtro.setNumeroPortasMin(dados.numeroPortasMin());
        filtro.setNumeroPortasMax(dados.numeroPortasMax());
        filtro.setNumeroAssentosMin(dados.numeroAssentosMin());
        filtro.setNumeroAssentosMax(dados.numeroAssentosMax());

        // som: so "true" e criterio; false/null = nao marcado.
        filtro.setSom(Boolean.TRUE.equals(dados.som()) ? Boolean.TRUE : null);
    }

    /** true quando o DTO tem pelo menos uma caracteristica marcada (depois da normalizacao). */
    public static boolean possuiAlgumCriterio(FiltroCarroDTO dto) {
        return dto != null && CompatibilidadeFiltro.possuiAlgumCriterio(novo(dto));
    }

    /** Entidade -> DTO de resposta (listas ordenadas; null -> null). */
    public static FiltroCarroDTO paraDTO(FiltroCarro filtro) {
        if (filtro == null) {
            return null;
        }
        return new FiltroCarroDTO(
                new TreeSet<>(filtro.getMarcas()),
                new TreeSet<>(filtro.getModelos()),
                new TreeSet<>(filtro.getCores()),
                new TreeSet<>(filtro.getCarrocerias()),
                new TreeSet<>(filtro.getMotores()),
                new TreeSet<>(filtro.getInjecoes()),
                new TreeSet<>(filtro.getAlimentacoes()),
                new TreeSet<>(filtro.getCombustiveis()),
                new TreeSet<>(filtro.getCambios()),
                new TreeSet<>(filtro.getTracoes()),
                new TreeSet<>(filtro.getSuspensoes()),
                new TreeSet<>(filtro.getFreios()),
                new TreeSet<>(filtro.getDirecoes()),
                new TreeSet<>(filtro.getRodas()),
                new TreeSet<>(filtro.getMateriaisRevestimentoInterno()),
                filtro.getAnoMin(), filtro.getAnoMax(),
                filtro.getQuantidadeCilindrosMin(), filtro.getQuantidadeCilindrosMax(),
                filtro.getLitragemMotorMin(), filtro.getLitragemMotorMax(),
                filtro.getAroMin(), filtro.getAroMax(),
                filtro.getNumeroPortasMin(), filtro.getNumeroPortasMax(),
                filtro.getNumeroAssentosMin(), filtro.getNumeroAssentosMax(),
                filtro.getSom());
    }

    // ==================================================================
    // AUXILIARES
    // ==================================================================

    private static FiltroCarroDTO vazio() {
        return new FiltroCarroDTO(null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    private static <T extends Comparable<T>> void validarFaixa(String nome, T minimo, T maximo) {
        if (minimo != null && maximo != null && minimo.compareTo(maximo) > 0) {
            throw new RegraDeNegocioException(
                    "A faixa de " + nome + " está invertida: o mínimo não pode ser maior que o máximo.");
        }
    }

    /** Com marcas marcadas, cada modelo tem de ser de uma delas (o OUTRO serve para todas). */
    private static void validarModelosDasMarcas(Collection<Marca> marcas, Collection<Modelo> modelos) {
        if (marcas == null || modelos == null) {
            return;
        }
        List<Marca> marcadas = marcas.stream().filter(Objects::nonNull).toList();
        if (marcadas.isEmpty()) {
            return;
        }
        List<String> foraDasMarcas = modelos.stream()
                .filter(Objects::nonNull)
                .filter(modelo -> marcadas.stream().noneMatch(modelo::pertenceA))
                .distinct()
                .map(modelo -> Modelo.descreverCarro(modelo.getMarca(), modelo))
                .toList();
        if (!foraDasMarcas.isEmpty()) {
            throw new RegraDeNegocioException("Há modelo de uma marca que não está marcada no filtro: "
                    + String.join(", ", foraDasMarcas) + ". Marque também a marca ou desmarque o modelo.");
        }
    }

    private static <T> void substituir(Set<T> destino, Collection<T> origem) {
        destino.clear();
        if (origem != null) {
            origem.stream().filter(Objects::nonNull).forEach(destino::add);
        }
    }
}
