package com.portfolio.api.service;

import com.portfolio.api.config.ContatoProperties;
import com.portfolio.api.dto.ContatoRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final EmailService service = new EmailService(mailSender, new ContatoProperties(
            "site@exemplo.com", "dono@exemplo.com", List.of(), 1024, null));

    @Test
    void respostaVaiParaOVisitante() {
        SimpleMailMessage email = enviar(new ContatoRequest("Ana", "ana@exemplo.com", "31 99999-0000", "Olá!"));

        assertThat(email.getReplyTo()).isEqualTo("ana@exemplo.com");
        assertThat(email.getFrom()).isEqualTo("site@exemplo.com");
        assertThat(email.getTo()).containsExactly("dono@exemplo.com");
        assertThat(email.getSubject()).isEqualTo("Novo Contato do Portfólio: Ana");
        assertThat(email.getText()).contains("Celular: 31 99999-0000", "Olá!");
    }

    @Test
    void celularVazioApareceComoNaoInformado() {
        assertThat(enviar(new ContatoRequest("Ana", "ana@exemplo.com", null, "Olá!")).getText())
                .contains("Celular: Não informado");
    }

    @Test
    void quebraDeLinhaNoNomeNaoCriaOutrosCampos() {
        SimpleMailMessage email = enviar(
                new ContatoRequest("Ana\r\nBcc: vitima@exemplo.com", "ana@exemplo.com", "", "Olá!"));

        assertThat(email.getSubject()).isEqualTo("Novo Contato do Portfólio: Ana Bcc: vitima@exemplo.com");
        assertThat(email.getText()).startsWith("Nome: Ana Bcc: vitima@exemplo.com\nE-mail: ana@exemplo.com\n");
    }

    private SimpleMailMessage enviar(ContatoRequest contato) {
        service.enviarEmailContato(contato);
        ArgumentCaptor<SimpleMailMessage> email = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(email.capture());
        return email.getValue();
    }
}
