package br.com.escaleira.escaleira_api.utils;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class EscaleiraUtil {

    private static final Pattern PATTERN_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int TAMANHO_MAXIMO_SENHA = 20;
    private static final int TAMANHO_MINIMO_SENHA = 8;

    public boolean validarEmail(String email) {
        return email != null
                &&  PATTERN_EMAIL.matcher(email).matches();
    }

    public boolean validarSenha(String senha) {
        return senha != null
                && senha.length() >= TAMANHO_MINIMO_SENHA
                && senha.length() <= TAMANHO_MAXIMO_SENHA;
    }

    public String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
