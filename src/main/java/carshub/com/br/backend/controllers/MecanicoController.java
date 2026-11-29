package carshub.com.br.backend.controllers;

import carshub.com.br.backend.config.UsuarioAutenticado;

import org.springframework.security.access.prepost.PreAuthorize;

import carshub.com.br.backend.models.dtos.AlteracaoSenhaDTO;
import carshub.com.br.backend.models.dtos.LatitudeLongitudeDTO;
import carshub.com.br.backend.models.dtos.PerfilUsuarioDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ImpactoServicosOfertadosDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ServicosOfertadosMecanicoDTO;
import carshub.com.br.backend.models.dtos.mecanicos.ServicosOfertadosPutDTO;
import carshub.com.br.backend.models.dtos.perfis.patches.PerfilMecanicoPatchDTO;
import carshub.com.br.backend.models.dtos.perfis.puts.PerfilMecanicoPutDTO;
import carshub.com.br.backend.services.MecanicoService;
import carshub.com.br.backend.services.file.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/carshub/mecanicos")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('MECANICO')")
public class MecanicoController {

    private final MecanicoService servicoMecanico;
    private final FileStorageService servicoArmazenamentoArquivo;

    /** REGRA 4.1: leitura do proprio perfil (com latitude/longitude, somente leitura). */
    @GetMapping("/perfil")
    public ResponseEntity<PerfilUsuarioDTO> buscarPerfil(@UsuarioAutenticado UUID id) {
        return ResponseEntity.ok(servicoMecanico.buscarPerfil(id));
    }

    @PutMapping("/perfil")
    public ResponseEntity<String> substituirPerfilCompleto(
            @UsuarioAutenticado UUID id,
            @Valid @RequestBody PerfilMecanicoPutDTO dados) {

        servicoMecanico.substituirPerfil(id, dados);
        return ResponseEntity.ok("Perfil do mecânico substituído com sucesso.");
    }

    @PatchMapping("/perfil")
    public ResponseEntity<String> atualizarPerfilParcial(
            @UsuarioAutenticado UUID id,
            @RequestBody PerfilMecanicoPatchDTO dados) {

        servicoMecanico.atualizarPerfilCondicional(id, dados);
        return ResponseEntity.ok("Perfil do mecânico modificado parcialmente com sucesso.");
    }

    /** Servicos ofertados atuais + se a alteracao esta bloqueada (servico em andamento). */
    @GetMapping("/servicos-ofertados")
    public ResponseEntity<ServicosOfertadosMecanicoDTO> buscarServicosOfertados(@UsuarioAutenticado UUID id) {
        return ResponseEntity.ok(servicoMecanico.buscarServicosOfertados(id));
    }

    /** Previsao do impacto da troca nos chamados abertos (nao grava nada). 409 se bloqueado. */
    @PostMapping("/servicos-ofertados/simulacao")
    public ResponseEntity<ImpactoServicosOfertadosDTO> simularServicosOfertados(
            @UsuarioAutenticado UUID id,
            @Valid @RequestBody ServicosOfertadosPutDTO dados) {
        return ResponseEntity.ok(servicoMecanico.simularServicosOfertados(id, dados));
    }

    /** Grava a troca e recalcula a rede deste mecanico. 409 se bloqueado. */
    @PutMapping("/servicos-ofertados")
    public ResponseEntity<ImpactoServicosOfertadosDTO> atualizarServicosOfertados(
            @UsuarioAutenticado UUID id,
            @Valid @RequestBody ServicosOfertadosPutDTO dados) {
        return ResponseEntity.ok(servicoMecanico.atualizarServicosOfertados(id, dados));
    }

    @PutMapping("/localizacao")
    public ResponseEntity<Void> atualizarLocalizacao(
            @UsuarioAutenticado UUID id,
            @Valid @RequestBody LatitudeLongitudeDTO dados) {

        servicoMecanico.atualizarLocalizacao(id, dados);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/foto-perfil")
    public ResponseEntity<String> enviarFotoPerfil(
            @UsuarioAutenticado UUID id,
            @RequestParam("arquivo") MultipartFile arquivo) {
        try {
            String uriDownloadArquivo = servicoArmazenamentoArquivo.salvarFotoPerfil(id, arquivo);
            return ResponseEntity.status(HttpStatus.CREATED).body(uriDownloadArquivo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao salvar imagem: " + e.getMessage());
        }
    }

    @PostMapping("/senha/solicitar-codigo")
    public ResponseEntity<String> solicitarCodigoAlteracaoSenha(@UsuarioAutenticado UUID id) {
        servicoMecanico.solicitarCodigoAlteracaoSenha(id);
        return ResponseEntity.ok("Enviamos um código de verificação para o seu e-mail.");
    }

    @PatchMapping("/senha")
    public ResponseEntity<String> alterarSenha(
            @UsuarioAutenticado UUID id,
            @Valid @RequestBody AlteracaoSenhaDTO dados) {
        servicoMecanico.alterarSenha(id, dados);
        return ResponseEntity.ok("Senha alterada com sucesso.");
    }
}