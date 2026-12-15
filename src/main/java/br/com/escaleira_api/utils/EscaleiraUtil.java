package br.com.escaleira_api.utils;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

@Component
public class EscaleiraUtil {

    private static final Pattern PATTERN_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int TAMANHO_SENHA = 8;

    public boolean validarEmail(String email) {
        return email != null
                &&  PATTERN_EMAIL.matcher(email).matches();
    }

    public boolean validarSenha(String senha) {
        return senha != null
                && senha.length() >= TAMANHO_SENHA;
    }
}
