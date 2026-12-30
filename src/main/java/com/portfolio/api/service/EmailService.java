package com.portfolio.api.service;

import com.portfolio.api.config.ContatoProperties;
import com.portfolio.api.dto.ContatoRequest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final ContatoProperties properties;

    public EmailService(JavaMailSender mailSender, ContatoProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    public void enviarEmailContato(ContatoRequest contato) {
        String nome = emUmaLinha(contato.nome());
        String celular = contato.celular() == null || contato.celular().isBlank()
                ? "Não informado"
                : emUmaLinha(contato.celular());

        SimpleMailMessage message = new SimpleMailMessage();
        // O Brevo só aceita remetentes verificados na conta; a resposta vai para o visitante
        message.setFrom(properties.remetente());
        message.setReplyTo(contato.email());
        message.setTo(properties.destinatario());
        message.setSubject("Novo Contato do Portfólio: " + nome);
        message.setText("""
                Nome: %s
                E-mail: %s
                Celular: %s

                Mensagem:
                %s
                """.formatted(nome, contato.email(), celular, contato.mensagem().strip()));

        mailSender.send(message);
    }

    // Impede que quebras de linha forjem outros campos no corpo ou no assunto
    private static String emUmaLinha(String texto) {
        return texto.replaceAll("[\\p{Cntrl}\\u2028\\u2029]+", " ").strip();
    }
}
