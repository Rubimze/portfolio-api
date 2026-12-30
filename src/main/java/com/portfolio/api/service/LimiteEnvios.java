package com.portfolio.api.service;

import com.portfolio.api.config.ContatoProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Limita os envios por visitante e no total dentro de uma janela de tempo.
 * O total protege a cota do Brevo mesmo que alguém troque ou falsifique o IP.
 * Fica em memória: basta para uma única instância e zera quando ela reinicia.
 */
@Component
public class LimiteEnvios {

    private final ContatoProperties.Limite limite;
    private final Clock relogio;
    private final Map<String, Integer> enviosPorIp = new HashMap<>();
    private Instant inicioDaJanela;
    private int total;

    @Autowired
    public LimiteEnvios(ContatoProperties properties) {
        this(properties.limite(), Clock.systemUTC());
    }

    LimiteEnvios(ContatoProperties.Limite limite, Clock relogio) {
        this.limite = limite;
        this.relogio = relogio;
        this.inicioDaJanela = relogio.instant();
    }

    public synchronized boolean permitir(String ip) {
        Instant agora = relogio.instant();
        if (!agora.isBefore(inicioDaJanela.plus(limite.janela()))) {
            enviosPorIp.clear();
            total = 0;
            inicioDaJanela = agora;
        }

        int doIp = enviosPorIp.getOrDefault(ip, 0);
        if (total >= limite.total() || doIp >= limite.porIp()) {
            return false;
        }
        enviosPorIp.put(ip, doIp + 1);
        total++;
        return true;
    }
}
