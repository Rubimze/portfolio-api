package com.portfolio.api.service;

import com.portfolio.api.config.ContatoProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LimiteEnviosTest {

    private final RelogioManual relogio = new RelogioManual();
    private LimiteEnvios limite;

    @BeforeEach
    void setUp() {
        limite = new LimiteEnvios(new ContatoProperties.Limite(2, 3, Duration.ofHours(1)), relogio);
    }

    @Test
    void bloqueiaOVisitanteQuePassaDoLimiteSemAfetarOsOutros() {
        assertThat(limite.permitir("a")).isTrue();
        assertThat(limite.permitir("a")).isTrue();
        assertThat(limite.permitir("a")).isFalse();
        assertThat(limite.permitir("b")).isTrue();
    }

    @Test
    void bloqueiaTodosQuandoOTotalAcaba() {
        limite.permitir("a");
        limite.permitir("b");
        limite.permitir("c");

        assertThat(limite.permitir("d")).isFalse();
    }

    @Test
    void liberaDeNovoQuandoAJanelaTermina() {
        limite.permitir("a");
        limite.permitir("a");

        relogio.avancar(Duration.ofMinutes(59));
        assertThat(limite.permitir("a")).isFalse();

        relogio.avancar(Duration.ofMinutes(1));
        assertThat(limite.permitir("a")).isTrue();
    }

    private static final class RelogioManual extends Clock {
        private Instant agora = Instant.parse("2026-01-01T00:00:00Z");

        void avancar(Duration tempo) {
            agora = agora.plus(tempo);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
