package com.portfolio.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContatoRequest(
        @NotBlank(message = "Informe seu nome.")
        @Size(max = 100, message = "O nome deve ter até 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe seu e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "O e-mail deve ter até 254 caracteres.")
        String email,

        @Size(max = 30, message = "O celular deve ter até 30 caracteres.")
        String celular,

        @NotBlank(message = "Escreva uma mensagem.")
        @Size(max = 5000, message = "A mensagem deve ter até 5000 caracteres.")
        String mensagem
) {}
