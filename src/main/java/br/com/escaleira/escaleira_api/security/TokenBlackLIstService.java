package br.com.escaleira.escaleira_api.security;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlackLIstService {

    private final Map<String, Date> tokensRevogados = new ConcurrentHashMap<>();

    public void revogarTokens(String token, Date expiracao) {
        limparExpirados();
        tokensRevogados.put(token, expiracao);
    }

    public boolean estaRevogado(String token) {
        return tokensRevogados.containsKey(token);
    }

    // Tokens expirados não ficam na lista
    private void limparExpirados() {
        Date agora = new Date();
        tokensRevogados.values().removeIf(expiracao -> expiracao.before(agora));
    }
}
