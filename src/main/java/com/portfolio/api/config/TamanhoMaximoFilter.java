package com.portfolio.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Recusa corpos grandes antes de o JSON ser interpretado. Lê no máximo o limite + 1 byte,
 * por isso também vale para requisições que não informam o Content-Length.
 */
@Component
public class TamanhoMaximoFilter extends OncePerRequestFilter {

    private final int limite;

    public TamanhoMaximoFilter(ContatoProperties properties) {
        this.limite = properties.tamanhoMaximoBytes();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (request.getContentLengthLong() > limite) {
            response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }

        byte[] corpo = request.getInputStream().readNBytes(limite + 1);
        if (corpo.length > limite) {
            response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }
        chain.doFilter(new RequisicaoComCorpo(request, corpo), response);
    }

    private static final class RequisicaoComCorpo extends HttpServletRequestWrapper {

        private final ServletInputStream entrada;

        private RequisicaoComCorpo(HttpServletRequest request, byte[] corpo) {
            super(request);
            this.entrada = new CorpoEmMemoria(corpo);
        }

        @Override
        public ServletInputStream getInputStream() {
            return entrada;
        }
    }

    private static final class CorpoEmMemoria extends ServletInputStream {

        private final ByteArrayInputStream bytes;

        private CorpoEmMemoria(byte[] corpo) {
            this.bytes = new ByteArrayInputStream(corpo);
        }

        @Override
        public int read() {
            return bytes.read();
        }

        @Override
        public int read(byte[] destino, int inicio, int tamanho) {
            return bytes.read(destino, inicio, tamanho);
        }

        @Override
        public boolean isFinished() {
            return bytes.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener listener) {
            throw new UnsupportedOperationException("Leitura assíncrona não é usada nesta API");
        }
    }
}
