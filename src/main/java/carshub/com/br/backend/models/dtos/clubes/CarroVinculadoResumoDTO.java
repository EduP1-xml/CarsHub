package carshub.com.br.backend.models.dtos.clubes;

import carshub.com.br.backend.models.enums.carros.Cor;
import carshub.com.br.backend.models.enums.carros.Marca;
import carshub.com.br.backend.models.enums.carros.Modelo;

import java.util.UUID;

/** Resumo de um carro vinculado a um clube (sem placa, por privacidade). */
public record CarroVinculadoResumoDTO(
        UUID idCarro,
        Marca marca,
        Modelo modelo,
        Integer ano,
        Cor cor,
        String fotoCapa
) {}
