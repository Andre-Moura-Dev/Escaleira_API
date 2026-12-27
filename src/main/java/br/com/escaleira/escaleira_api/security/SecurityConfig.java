package br.com.escaleira.escaleira_api.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] ROTAS_PUBLICAS = {
            "/api/auth/**",   // login, refresh, logout
    };
    private static final String ROTA_CADASTRO = "/api/usuarios/cadastrar";   // POST público (cadastro)
    private static final String ROTA_LISTAR_USUARIOS = "/api/usuarios/listar";
    private static final String ROTA_DELETAR_USUARIO = "/api/usuarios/deletar/**";

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                // Usa o CorsConfig (WebMvcConfigurer) que já existe no projeto
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(ROTAS_PUBLICAS).permitAll()
                        .requestMatchers(HttpMethod.POST, ROTA_CADASTRO).permitAll()
                        // Somente ADMINISTRADOR (o service também confere, como segunda camada)
                        .requestMatchers(HttpMethod.GET, ROTA_LISTAR_USUARIOS).hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, ROTA_DELETAR_USUARIO).hasRole("ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        // Sem token / token inválido -> 401 (o interceptor do Angular usa isso para o refresh)
                        .authenticationEntryPoint((request, response, e) ->
                                mensagemErrorAPI(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Operação Inválida! Usuário Não autenticado."))
                        // Logado, mas sem permissão -> 403
                        .accessDeniedHandler((request, response, e) ->
                                mensagemErrorAPI(response, HttpServletResponse.SC_FORBIDDEN,
                                        "Operação Inválida! O Usuário não tem permissão para acessar este recurso."))
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Evita que o filtro JWT rode duas vezes (como filtro de servlet e dentro da cadeia do Security)
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static void mensagemErrorAPI(HttpServletResponse response, int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"mensagem\":\"" + mensagem + "\"}");
    }
}