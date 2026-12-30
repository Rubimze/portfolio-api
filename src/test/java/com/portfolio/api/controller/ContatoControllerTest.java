package com.portfolio.api.controller;

import com.portfolio.api.service.EmailService;
import com.portfolio.api.service.LimiteEnvios;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContatoController.class)
class ContatoControllerTest {

    private static final String SITE = "https://rubimze.github.io";
    private static final String VALIDO = """
            {"nome":"Ana","email":"ana@exemplo.com","celular":"","mensagem":"Olá!"}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EmailService emailService;

    @MockitoBean
    private LimiteEnvios limiteEnvios;

    @BeforeEach
    void setUp() {
        when(limiteEnvios.permitir(anyString())).thenReturn(true);
    }

    @Test
    void enviaMensagemValida() throws Exception {
        mvc.perform(contato(VALIDO)).andExpect(status().isOk());
        verify(emailService).enviarEmailContato(any());
    }

    @Test
    void recusaCorpoVazioApontandoOsCampos() throws Exception {
        mvc.perform(contato("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.mensagem").exists());
        verify(emailService, never()).enviarEmailContato(any());
    }

    @ParameterizedTest
    @CsvSource({"nao-e-email", "'a@exemplo.com\\nINFO linha falsa'", "'a@exemplo.com,b@exemplo.com'"})
    void recusaEmailInvalido(String email) throws Exception {
        mvc.perform(contato("""
                        {"nome":"Ana","email":"%s","mensagem":"Olá!"}""".formatted(email)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
        verify(emailService, never()).enviarEmailContato(any());
    }

    @Test
    void recusaMensagemLongaDemais() throws Exception {
        mvc.perform(contato("""
                        {"nome":"Ana","email":"ana@exemplo.com","mensagem":"%s"}""".formatted("a".repeat(5001))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.mensagem").exists());
    }

    @Test
    void recusaCorpoGrandeAntesDeLerOJson() throws Exception {
        mvc.perform(contato("a".repeat(65537))).andExpect(status().isContentTooLarge());
    }

    @Test
    void recusaQuandoOLimiteAcaba() throws Exception {
        when(limiteEnvios.permitir("203.0.113.7")).thenReturn(false);

        mvc.perform(contato(VALIDO).header("X-Forwarded-For", "203.0.113.7, 10.0.0.1"))
                .andExpect(status().isTooManyRequests());
        verify(emailService, never()).enviarEmailContato(any());
    }

    @Test
    void falhaNoSmtpViraErro500() throws Exception {
        doThrow(new MailSendException("smtp fora do ar")).when(emailService).enviarEmailContato(any());

        mvc.perform(contato(VALIDO)).andExpect(status().isInternalServerError());
    }

    @Test
    void liberaCorsSomenteParaOSite() throws Exception {
        mvc.perform(preflight(SITE))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", SITE));
        mvc.perform(preflight("https://outro-site.example")).andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder contato(String json) {
        return post("/api/contato").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private static MockHttpServletRequestBuilder preflight(String origem) {
        return options("/api/contato")
                .header("Origin", origem)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type");
    }
}
