package carshub.com.br.backend.models.dtos.clubes;

import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;

import java.util.UUID;

/**
 * Carro da garagem do usuario logado que atende ao gosto do clube
 * (GET /clubes/{id}/meus-carros-compativeis). vinculado = ja esta no clube.
 */
public record CarroCompativelDTO(
        UUID idCarro,
        Marca marca,
        Modelo modelo,
        Integer ano,
        Cor cor,
        String fotoCapa,
        boolean vinculado
) {}
