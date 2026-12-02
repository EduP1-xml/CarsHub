package carshub.com.br.backend.services.file;

import carshub.com.br.backend.exceptions.RegraDeNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * FOTOS: contrato unico de edicao das fotos de carro, evento e clube
 * (PUT .../{id}/fotos — ver ListaFotosDTO).
 *
 * Ordem segura:
 *   1) valida TUDO antes de gravar qualquer arquivo (422 com mensagem clara):
 *      - toda URL citada ja pertence a entidade (nenhuma URL externa entra);
 *      - todo "novo:N" aponta para um arquivo enviado, e todo arquivo enviado
 *        e usado exatamente uma vez;
 *      - sem itens repetidos;
 *      - total ate app.fotos.maximo (lista vazia e permitida);
 *   2) grava os arquivos novos (apagados se a transacao for desfeita);
 *   3) devolve a lista final; as fotos que sairam sao apagadas do storage
 *      DEPOIS do commit.
 */
@Component
@RequiredArgsConstructor
public class MontadorListaFotos {

    public static final String PREFIXO_NOVO = "novo:";

    private final FileStorageService storage;
    private final ValidadorFotos validadorFotos;

    /**
     * @param atuais       fotos atuais da entidade (na ordem gravada)
     * @param pedidas      lista final pedida pelo cliente
     * @param arquivos     arquivos novos referenciados por "novo:N" (pode ser null)
     * @param nomeEntidade "carro", "evento" ou "clube" (para as mensagens)
     * @param pastaDono    pasta do dono no storage (colecionador/organizador/entusiasta)
     * @param idDono       id do dono (pasta do storage)
     * @return a lista final, pronta para gravar na entidade
     */
    public List<String> montar(List<String> atuais, List<String> pedidas, List<MultipartFile> arquivos,
                               String nomeEntidade, String pastaDono, UUID idDono) {
        List<MultipartFile> novos = arquivos == null ? List.of() : arquivos;
        Set<String> atuaisValidas = new HashSet<>();
        if (atuais != null) {
            atuais.stream().filter(Objects::nonNull).forEach(atuaisValidas::add);
        }

        validadorFotos.validarQuantidade(pedidas.size());

        // 1) validacao completa, sem tocar no storage
        Set<String> vistos = new HashSet<>();
        boolean[] arquivoUsado = new boolean[novos.size()];
        for (String item : pedidas) {
            if (item == null || item.isBlank()) {
                throw new RegraDeNegocioException("A lista de fotos tem um item vazio.");
            }
            if (!vistos.add(item)) {
                throw new RegraDeNegocioException("A mesma foto foi informada mais de uma vez.");
            }
            if (item.startsWith(PREFIXO_NOVO)) {
                int indice = indiceDoNovo(item, novos.size());
                if (arquivoUsado[indice]) { // ex.: "novo:0" e "novo:00"
                    throw new RegraDeNegocioException("A mesma foto foi informada mais de uma vez.");
                }
                if (novos.get(indice) == null || novos.get(indice).isEmpty()) {
                    throw new RegraDeNegocioException("Uma das fotos novas está vazia.");
                }
                arquivoUsado[indice] = true;
            } else if (!atuaisValidas.contains(item)) {
                throw new RegraDeNegocioException("Uma das fotos informadas não pertence a este " + nomeEntidade + ".");
            }
        }
        for (boolean usado : arquivoUsado) {
            if (!usado) {
                throw new RegraDeNegocioException("Toda foto nova enviada precisa ter uma posição na lista de fotos.");
            }
        }

        // 2) grava os arquivos novos (na ordem dos indices)
        List<String> urlsNovas = new ArrayList<>(novos.size());
        for (MultipartFile arquivo : novos) {
            urlsNovas.add(storage.salvarArquivo(arquivo, pastaDono, idDono));
        }
        storage.excluirSeTransacaoFalhar(urlsNovas);

        // 3) lista final + fotos que sairam (apagadas apos o commit)
        List<String> finais = new ArrayList<>(pedidas.size());
        for (String item : pedidas) {
            finais.add(item.startsWith(PREFIXO_NOVO)
                    ? urlsNovas.get(Integer.parseInt(item.substring(PREFIXO_NOVO.length())))
                    : item);
        }
        List<String> removidas = atuaisValidas.stream().filter(url -> !finais.contains(url)).toList();
        storage.excluirDepoisDoCommit(removidas);
        return finais;
    }

    private static int indiceDoNovo(String item, int totalArquivos) {
        try {
            int indice = Integer.parseInt(item.substring(PREFIXO_NOVO.length()));
            if (indice >= 0 && indice < totalArquivos) {
                return indice;
            }
        } catch (NumberFormatException ignorado) {
            // cai na mensagem abaixo
        }
        throw new RegraDeNegocioException("Uma das fotos novas não corresponde a nenhum arquivo enviado.");
    }
}
