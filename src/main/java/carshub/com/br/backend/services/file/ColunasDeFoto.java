package carshub.com.br.backend.services.file;

import java.util.List;

/**
 * FOTOS: todas as colunas do banco que guardam URL de foto (listas de carro,
 * evento e clube, foto de perfil e evidencias dos servicos), usadas pela
 * varredura de arquivos orfaos. Coluna nova de foto precisa entrar AQUI, senao a
 * varredura apagaria os arquivos dela.
 */
public final class ColunasDeFoto {

    public record Coluna(String tabela, String coluna) {
    }

    public static final List<Coluna> TODAS = List.of(
            new Coluna("FotosCarro_Carro", "fotosCarro_Carro"),
            new Coluna("UrlFoto_Evento", "urlFotoEvento_Evento"),
            new Coluna("FotosClube_Clube", "urlFotoClube_Clube"),
            new Coluna("Usuario", "urlFotoPerfil_Usuario"),
            new Coluna("ServicoMecanico", "urlFotoInicial_ServicoMecanico"),
            new Coluna("ServicoMecanico", "urlFotoFinalEntusiasta_ServicoMecanico"),
            new Coluna("ServicoMecanico", "urlFotoFinalMecanico_ServicoMecanico"),
            new Coluna("ServicoGuincho", "urlFotoInicial_ServicoGuincho"),
            new Coluna("ServicoGuincho", "urlFotoFinalEntusiasta_ServicoGuincho"),
            new Coluna("ServicoGuincho", "urlFotoFinalGuincho_ServicoGuincho"));

    private ColunasDeFoto() {
    }
}
