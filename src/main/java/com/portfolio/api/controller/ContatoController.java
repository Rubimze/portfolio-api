package com.portfolio.api.controller;

import com.portfolio.api.dto.ContatoRequest;
import com.portfolio.api.service.EmailService;
import com.portfolio.api.service.LimiteEnvios;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contato")
public class ContatoController {

    private static final Logger log = LoggerFactory.getLogger(ContatoController.class);

    private final EmailService emailService;
    private final LimiteEnvios limiteEnvios;

    public ContatoController(EmailService emailService, LimiteEnvios limiteEnvios) {
        this.emailService = emailService;
        this.limiteEnvios = limiteEnvios;
    }

    @PostMapping
    public ResponseEntity<String> receberContato(@Valid @RequestBody ContatoRequest contato,
                                                 HttpServletRequest requisicao) {
        if (!limiteEnvios.permitir(ipDoVisitante(requisicao))) {
            log.warn("Envio recusado: limite de mensagens atingido.");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Muitas mensagens enviadas. Tente novamente mais tarde.");
        }

        try {
            emailService.enviarEmailContato(contato);
            log.info("Mensagem de contato entregue ao SMTP.");
            return ResponseEntity.ok("Mensagem enviada com sucesso!");
        } catch (MailException e) {
            log.error("Falha ao enviar a mensagem de contato.", e);
            return ResponseEntity.internalServerError().body("Erro ao enviar mensagem.");
        }
    }

    // Na Render a conexão chega por um proxy; o IP do visitante vem nestes cabeçalhos
    private static String ipDoVisitante(HttpServletRequest requisicao) {
        String cloudflare = requisicao.getHeader("CF-Connecting-IP");
        if (cloudflare != null && !cloudflare.isBlank()) {
            return cloudflare.trim();
        }
        String encaminhado = requisicao.getHeader("X-Forwarded-For");
        if (encaminhado != null && !encaminhado.isBlank()) {
            return encaminhado.split(",", 2)[0].trim();
        }
        return requisicao.getRemoteAddr();
    }
}
