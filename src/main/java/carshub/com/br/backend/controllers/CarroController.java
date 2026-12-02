package carshub.com.br.backend.controllers;

import carshub.com.br.backend.config.UsuarioAutenticado;

import org.springframework.security.access.prepost.PreAuthorize;

import carshub.com.br.backend.models.dtos.PaginaRespostaDTO;
import carshub.com.br.backend.models.dtos.carros.CarroPatchDTO;
import carshub.com.br.backend.models.dtos.carros.CarroRegistroDTO;
import carshub.com.br.backend.models.dtos.carros.CarroRespostaDTO;
import carshub.com.br.backend.models.dtos.fotos.ListaFotosDTO;
import carshub.com.br.backend.services.CarroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/carshub/colecionador/carros")
@PreAuthorize("hasAuthority('ENTUSIASTA')")
public class CarroController {

    private final CarroService servicoCarro;

    public CarroController(CarroService servicoCarro) {
        this.servicoCarro = servicoCarro;
    }

    // POST multipart: "dados" + "arquivos" (opcional, na ordem; a primeira e a capa).
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<CarroRespostaDTO> registrarCarro(
            @RequestPart("dados") @Valid CarroRegistroDTO dados,
            @RequestPart(value = "arquivos", required = false) List<MultipartFile> arquivos,
            @UsuarioAutenticado UUID idEntusiasta) {

        CarroRespostaDTO carroSalvo = servicoCarro.registrarCarro(dados, arquivos, idEntusiasta);
        return ResponseEntity.status(HttpStatus.CREATED).body(carroSalvo);
    }

    @GetMapping
    public ResponseEntity<PaginaRespostaDTO<CarroRespostaDTO>> listarCarros(
            @UsuarioAutenticado UUID idEntusiasta,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamanho", defaultValue = "5") int tamanho) {
        return ResponseEntity.ok(PaginaRespostaDTO.de(
                servicoCarro.listarCarrosDoColecionador(idEntusiasta, pagina, tamanho)));
    }

    @GetMapping("/{idCarro}")
    public ResponseEntity<CarroRespostaDTO> buscarCarro(
            @PathVariable UUID idCarro,
            @UsuarioAutenticado UUID idEntusiasta) {
        CarroRespostaDTO carro = servicoCarro.buscarCarroPorId(idCarro, idEntusiasta);
        return ResponseEntity.ok(carro);
    }

    // PUT (JSON): substitui todos os DADOS do carro. As fotos nao mudam.
    @PutMapping(value = "/{idCarro}", consumes = {"application/json"})
    public ResponseEntity<CarroRespostaDTO> substituirCarro(
            @PathVariable UUID idCarro,
            @UsuarioAutenticado UUID idEntusiasta,
            @RequestBody @Valid CarroRegistroDTO dados) {
        CarroRespostaDTO carroAtualizado = servicoCarro.substituirCarro(idCarro, dados, idEntusiasta);
        return ResponseEntity.ok(carroAtualizado);
    }

    // PATCH (JSON): altera so os DADOS enviados. As fotos nao mudam.
    @PatchMapping(value = "/{idCarro}", consumes = {"application/json"})
    public ResponseEntity<CarroRespostaDTO> atualizarCarroParcial(
            @PathVariable UUID idCarro,
            @UsuarioAutenticado UUID idEntusiasta,
            @RequestBody @Valid CarroPatchDTO dados) {
        CarroRespostaDTO carroAtualizado = servicoCarro.atualizarCarroCondicional(idCarro, dados, idEntusiasta);
        return ResponseEntity.ok(carroAtualizado);
    }

    /**
     * FOTOS (edicao independente dos dados): multipart com "dados" = lista FINAL
     * de fotos na ordem (URLs atuais e "novo:N"; posicao 0 = capa) e "arquivos"
     * = fotos novas. Ver ListaFotosDTO.
     */
    @PutMapping(value = "/{idCarro}/fotos", consumes = {"multipart/form-data"})
    public ResponseEntity<CarroRespostaDTO> atualizarFotos(
            @PathVariable UUID idCarro,
            @UsuarioAutenticado UUID idEntusiasta,
            @RequestPart("dados") @Valid ListaFotosDTO dados,
            @RequestPart(value = "arquivos", required = false) List<MultipartFile> arquivos) {
        return ResponseEntity.ok(servicoCarro.atualizarFotos(idCarro, dados, arquivos, idEntusiasta));
    }

    @DeleteMapping("/{idCarro}")
    public ResponseEntity<Void> removerCarro(
            @PathVariable UUID idCarro,
            @UsuarioAutenticado UUID idEntusiasta) {
        servicoCarro.removerCarro(idCarro, idEntusiasta);
        return ResponseEntity.noContent().build();
    }
}