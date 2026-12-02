package carshub.com.br.backend.controllers;

import carshub.com.br.backend.config.UsuarioAutenticado;

import org.springframework.security.access.prepost.PreAuthorize;

import carshub.com.br.backend.models.dtos.PaginaRespostaDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoPatchDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoPutDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoRegistroDTO;
import carshub.com.br.backend.models.dtos.eventos.EventoRespostaDTO;
import carshub.com.br.backend.models.dtos.fotos.ListaFotosDTO;
import carshub.com.br.backend.models.enums.eventos.StatusEvento;
import carshub.com.br.backend.services.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/carshub/organizadores/eventos")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ORGANIZADOR_EVENTO')")
public class EventoController {

    private final EventoService servicoEvento;

    // POST multipart: "dados" + "arquivos" (opcional, na ordem; a primeira e a capa).
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<EventoRespostaDTO> criarEvento(
            @RequestPart("dados") @Valid EventoRegistroDTO dados,
            @RequestPart(value = "arquivos", required = false) List<MultipartFile> arquivos,
            @UsuarioAutenticado UUID idOrganizador) {

        EventoRespostaDTO eventoSalvo = servicoEvento.criarEvento(dados, arquivos, idOrganizador);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoSalvo);
    }

    @GetMapping
    public ResponseEntity<PaginaRespostaDTO<EventoRespostaDTO>> listarMeusEventos(
            @UsuarioAutenticado UUID idOrganizador,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamanho", defaultValue = "5") int tamanho) {
        return ResponseEntity.ok(PaginaRespostaDTO.de(
                servicoEvento.listarMeusEventos(idOrganizador, pagina, tamanho)));
    }

    @GetMapping("/{idEvento}")
    public ResponseEntity<EventoRespostaDTO> buscarEvento(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador) {
        EventoRespostaDTO evento = servicoEvento.buscarMeuEventoPorId(idEvento, idOrganizador);
        return ResponseEntity.ok(evento);
    }

    // PUT (JSON): substitui todos os DADOS do evento. As fotos nao mudam.
    @PutMapping(value = "/{idEvento}", consumes = {"application/json"})
    public ResponseEntity<EventoRespostaDTO> substituirEvento(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador,
            @RequestBody @Valid EventoPutDTO dados) {
        EventoRespostaDTO eventoAtualizado = servicoEvento.substituirEvento(idEvento, dados, idOrganizador);
        return ResponseEntity.ok(eventoAtualizado);
    }

    // PATCH (JSON): so os DADOS enviados. F31: @Valid ativa o Bean Validation do EventoPatchDTO.
    @PatchMapping(value = "/{idEvento}", consumes = {"application/json"})
    public ResponseEntity<EventoRespostaDTO> atualizarEventoParcial(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador,
            @RequestBody @Valid EventoPatchDTO dados) {
        EventoRespostaDTO eventoAtualizado = servicoEvento.atualizarEventoCondicional(idEvento, dados, idOrganizador);
        return ResponseEntity.ok(eventoAtualizado);
    }

    /**
     * FOTOS (edicao independente dos dados): "dados" = lista FINAL na ordem
     * (URLs atuais e "novo:N"; posicao 0 = capa) e "arquivos" = fotos novas.
     */
    @PutMapping(value = "/{idEvento}/fotos", consumes = {"multipart/form-data"})
    public ResponseEntity<EventoRespostaDTO> atualizarFotos(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador,
            @RequestPart("dados") @Valid ListaFotosDTO dados,
            @RequestPart(value = "arquivos", required = false) List<MultipartFile> arquivos) {
        return ResponseEntity.ok(servicoEvento.atualizarFotos(idEvento, dados, arquivos, idOrganizador));
    }

    @PatchMapping("/{idEvento}/status")
    public ResponseEntity<EventoRespostaDTO> alterarStatus(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador,
            @RequestParam StatusEvento novoStatus) {
        EventoRespostaDTO eventoAtualizado = servicoEvento.alterarStatusEvento(idEvento, novoStatus, idOrganizador);
        return ResponseEntity.ok(eventoAtualizado);
    }

    @DeleteMapping("/{idEvento}")
    public ResponseEntity<Void> excluirEvento(
            @PathVariable UUID idEvento,
            @UsuarioAutenticado UUID idOrganizador) {
        servicoEvento.excluirEvento(idEvento, idOrganizador);
        return ResponseEntity.noContent().build();
    }
}