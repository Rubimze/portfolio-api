package com.portfolio.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties("app.contato")
public record ContatoProperties(
        String remetente,
        String destinatario,
        List<String> origensPermitidas,
        int tamanhoMaximoBytes,
        Limite limite
) {
    public record Limite(int porIp, int total, Duration janela) {}
}
