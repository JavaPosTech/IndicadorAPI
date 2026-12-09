package br.com.fiap.indicadorapi.infra.handler.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MethodArgumentNotValidResponseDTO(

        @Schema(example = "municipioIbge")
        String campo,

        @Schema(example = "O código IBGE do município deve ter 7 dígitos!")
        String mensagem

) {}