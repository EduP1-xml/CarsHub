package carshub.com.br.backend.tasks;

import carshub.com.br.backend.models.entities.Carro;
import carshub.com.br.backend.models.entities.Entusiasta;
import carshub.com.br.backend.services.file.FileStorageService;
import carshub.com.br.backend.services.file.VarreduraArquivosOrfaos;
import carshub.com.br.backend.testsupport.TesteIntegracaoBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static carshub.com.br.backend.testsupport.FabricaDeDados.cpfUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarCarro;
import static carshub.com.br.backend.testsupport.FabricaDeDados.criarColecionador;
import static carshub.com.br.backend.testsupport.FabricaDeDados.emailUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.placaUnico;
import static carshub.com.br.backend.testsupport.FabricaDeDados.sufixoUnico;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * FOTOS (etapa 5): varredura diaria de arquivos orfaos. Cada teste trabalha numa
 * subpasta PROPRIA de uploads/ (disco local no profile de teste), para nao tocar
 * nos arquivos de outros testes nem nos do desenvolvimento.
 */
class ArquivosOrfaosIntegrationTest extends TesteIntegracaoBase {

    private static final Duration UM_DIA = Duration.ofHours(24);

    @Autowired
    private VarreduraArquivosOrfaos varredura;

    @Autowired
    private ArquivosOrfaosTask task;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${app.upload.dir}")
    private String diretorioUpload;

    private String subpasta;
    private Path pasta;

    @BeforeEach
    void criarPasta() throws IOException {
        subpasta = "teste-orfaos/" + UUID.randomUUID() + "/";
        pasta = Paths.get(diretorioUpload).toAbsolutePath().normalize().resolve(subpasta);
        Files.createDirectories(pasta);
    }

    @AfterEach
    void apagarPasta() throws IOException {
        FileSystemUtils.deleteRecursively(pasta);
    }

    private Path arquivo(String nome, Duration idade) throws IOException {
        Path caminho = pasta.resolve(nome);
        Files.write(caminho, new byte[]{1, 2, 3});
        Files.setLastModifiedTime(caminho, FileTime.from(Instant.now().minus(idade)));
        return caminho;
    }

    private String url(String nome) {
        return "/uploads/" + subpasta + nome;
    }

    private static byte[] bytesDoUuid(UUID id) {
        return ByteBuffer.allocate(16).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).array();
    }

    private Carro carroComFotos(String... urls) {
        Entusiasta entusiasta = criarColecionador(repositorioEntusiasta, emailUnico("orfaos" + sufixoUnico()), cpfUnico());
        Carro carro = criarCarro(repositorioCarro, entusiasta.getColecionador(), placaUnico());
        String insercao = "INSERT INTO FotosCarro_Carro (idCarro_Carro, fotosCarro_Carro, ordemFoto_Carro) VALUES (?, ?, ?)";
        for (int i = 0; i < urls.length; i++) {
            jdbcTemplate.update(insercao, bytesDoUuid(carro.getId()), urls[i], i);
        }
        return carro;
    }

    @Test
    @DisplayName("apaga o arquivo sem referencia com mais de 24h e mantem o recente e o referenciado")
    void apagaSoOrfaoAntigo() throws IOException {
        Path orfaoAntigo = arquivo("orfao-antigo.jpg", Duration.ofHours(30));
        Path orfaoRecente = arquivo("orfao-recente.jpg", Duration.ofHours(2));
        Path referenciado = arquivo("referenciado.jpg", Duration.ofDays(10));
        carroComFotos(url("referenciado.jpg"));

        VarreduraArquivosOrfaos.Resultado resultado = varredura.varrer(subpasta, UM_DIA);

        assertThat(Files.exists(orfaoAntigo)).isFalse();
        assertThat(Files.exists(orfaoRecente)).isTrue();
        assertThat(Files.exists(referenciado)).isTrue();
        assertThat(resultado.analisados()).isEqualTo(3);
        assertThat(resultado.removidos()).isEqualTo(1);
        assertThat(resultado.falhas()).isZero();
    }

    @Test
    @DisplayName("subpastas sao varridas e uma segunda rodada nao encontra mais nada para apagar")
    void subpastasEIdempotencia() throws IOException {
        Files.createDirectories(pasta.resolve("interna"));
        Path aninhado = arquivo("interna/aninhado.jpg", Duration.ofHours(48));

        VarreduraArquivosOrfaos.Resultado primeira = varredura.varrer(subpasta, UM_DIA);
        VarreduraArquivosOrfaos.Resultado segunda = varredura.varrer(subpasta, UM_DIA);

        assertThat(Files.exists(aninhado)).isFalse();
        assertThat(primeira.removidos()).isEqualTo(1);
        assertThat(segunda.removidos()).isZero();
    }

    @Test
    @DisplayName("com a limpeza desligada a task nao apaga nada")
    void taskDesligadaNaoApaga() throws IOException {
        Path orfao = arquivo("desligada.jpg", Duration.ofDays(30));
        ReflectionTestUtils.setField(task, "habilitada", false);
        try {
            task.removerArquivosOrfaos();
        } finally {
            ReflectionTestUtils.setField(task, "habilitada", true);
        }
        assertThat(Files.exists(orfao)).isTrue();
    }

    @Test
    @DisplayName("so a URL relativa do storage protege o arquivo; com host, porta ou externa nao conta")
    void soFormatoRelativoEAceito() throws IOException {
        Path relativa = arquivo("relativa.jpg", Duration.ofDays(5));
        Path comHost = arquivo("com-host.jpg", Duration.ofDays(5));
        carroComFotos(url("relativa.jpg"), "http://localhost:8080/uploads/" + subpasta + "com-host.jpg");

        varredura.varrer(subpasta, UM_DIA);

        assertThat(Files.exists(relativa)).isTrue();
        assertThat(Files.exists(comHost)).isFalse();
    }

    @Test
    @DisplayName("caminho do storage: so o formato relativo /uploads/... e aceito")
    void caminhoRelativoDaUrl() {
        assertThat(fileStorageService.caminhoRelativoDaUrl("/uploads/colecionador/1/a.jpg")).contains("colecionador/1/a.jpg");
        assertThat(fileStorageService.caminhoRelativoDaUrl("http://localhost/uploads/colecionador/1/a.jpg")).isEmpty();
        assertThat(fileStorageService.caminhoRelativoDaUrl("https://externo.com/foto.jpg")).isEmpty();
        assertThat(fileStorageService.caminhoRelativoDaUrl("/uploads/../segredo.txt")).isEmpty();
        assertThat(fileStorageService.caminhoRelativoDaUrl(null)).isEmpty();
    }
}
