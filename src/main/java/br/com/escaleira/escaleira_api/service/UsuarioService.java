package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.AlterarSenhaDTO;
import br.com.escaleira.escaleira_api.dto.UsuarioDTO;
import br.com.escaleira.escaleira_api.entity.UsuarioEntity;
import br.com.escaleira.escaleira_api.enums.TipoUsuario;
import br.com.escaleira.escaleira_api.repository.UsuarioRepository;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.utils.EscaleiraUtil;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private static final String ROLE_ADMINISTRADOR = "ROLE_ADMINISTRADOR";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EscaleiraUtil escaleiraUtil;

    // Somente ADMINISTRADOR
    public List<UsuarioDTO> listarTodos() throws DefaultExceptionHandler {
        try {
            exigirAdministrador();

            return usuarioRepository.findAll()
                    .stream()
                    .map(this::converterParaDTO)
                    .toList();
        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // Cadastro público: sempre cria como VISITANTE e ativo
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public UsuarioDTO cadastrarUsuario(UsuarioDTO usuarioDTO) throws DefaultExceptionHandler {
        try {

            if (usuarioDTO == null || usuarioDTO.getNome() == null || usuarioDTO.getNome().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome é obrigatório."
                );
            }

            String nome = usuarioDTO.getNome().trim();

            if (nome.length() > 150) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome deve ter no máximo 150 caracteres."
                );
            }

            if (usuarioDTO.getEmail() == null || usuarioDTO.getEmail().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo e-mail é obrigatório."
                );
            }

            String email = escaleiraUtil.normalizarEmail(usuarioDTO.getEmail());

            if (email.length() > 180) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo e-mail deve ter no máximo 180 caracteres."
                );
            }

            if (!escaleiraUtil.validarEmail(email)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Por favor, informe um formato de e-mail correto."
                );
            }

            if (usuarioRepository.existsByEmailIgnoreCase(email)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Já existe um usuário com este e-mail."
                );
            }

            if (usuarioDTO.getSenha() == null || usuarioDTO.getSenha().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo senha é obrigatório."
                );
            }

            if (!escaleiraUtil.validarSenha(usuarioDTO.getSenha())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! A senha precisa ter no máximo 8 caracteres."
                );
            }

            UsuarioEntity usuario = new UsuarioEntity();

            usuario.setNome(nome);
            usuario.setEmail(email);
            usuario.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
            usuario.setTipoUsuario(TipoUsuario.VISITANTE);   // nunca vem do cliente
            usuario.setAtivo(true);                          // nunca vem do cliente
            // criadoEm e atualizadoEm são preenchidos pelo @PrePersist

            UsuarioEntity usuarioSalvo = usuarioRepository.save(usuario);

            return converterParaDTO(usuarioSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // ADMINISTRADOR ou o próprio usuário
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public UsuarioDTO atualizarUsuario(Long idUsuario, UsuarioDTO usuarioDTO) throws DefaultExceptionHandler {
        try {
            UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Usuário não encontrado para a atualização."
                    ));

            exigirAdministradorOuProprio(usuario);

            if (usuarioDTO == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Corpo da requisição é obrigatório."
                );
            }

            if (usuarioDTO.getNome() != null) {
                if (usuarioDTO.getNome().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome é obrigatório."
                    );
                }

                String nome = usuarioDTO.getNome().trim();

                if (nome.length() > 150) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome deve ter no máximo 150 caracteres."
                    );
                }

                usuario.setNome(nome);
            }

            if (usuarioDTO.getEmail() != null) {
                if (usuarioDTO.getEmail().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo e-mail é obrigatório."
                    );
                }

                String email = escaleiraUtil.normalizarEmail(usuarioDTO.getEmail());

                if (email.length() > 180) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo e-mail deve ter no máximo 180 caracteres."
                    );
                }

                if (!escaleiraUtil.validarEmail(email)) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Por favor, informe um formato de e-mail correto."
                    );
                }

                // Ignora o próprio usuário: manter o mesmo e-mail não é duplicidade
                if (usuarioRepository.existsByEmailIgnoreCaseAndIdUsuarioNot(email, idUsuario)) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Já existe um usuário com este e-mail."
                    );
                }

                usuario.setEmail(email);
            }

            if (usuarioDTO.getSenha() != null) {
                // O próprio usuário troca a senha somente pelo fluxo de alterar senha (exige a senha atual)
                if (!ehAdministrador(autenticacaoAtual())) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Para trocar a senha, utilize a opção de alterar senha."
                    );
                }

                if (usuarioDTO.getSenha().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo senha é obrigatório."
                    );
                }

                if (!escaleiraUtil.validarSenha(usuarioDTO.getSenha())) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! A senha deve ter no mínimo 8 caracteres."
                    );
                }

                usuario.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
            }

            // tipoUsuario e ativo não são alterados por aqui

            UsuarioEntity usuarioAtualizado = usuarioRepository.save(usuario);

            return converterParaDTO(usuarioAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // Somente ADMINISTRADOR
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarUsuario(Long idUsuario) throws DefaultExceptionHandler {
        try {
            exigirAdministrador();

            UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Usuário não encontrado para deletar."
                    ));

            usuarioRepository.delete(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // ADMINISTRADOR ou o próprio usuário
    public UsuarioDTO buscarPorId(Long idUsuario) throws DefaultExceptionHandler {
        try {
            UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Usuário não encontrado."
                    ));

            exigirAdministradorOuProprio(usuario);

            return converterParaDTO(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // ADMINISTRADOR ou o próprio usuário
    public UsuarioDTO buscarPorEmail(String email) throws DefaultExceptionHandler {
        try {
            if (email == null || email.isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo e-mail é obrigatório."
                );
            }

            UsuarioEntity usuario = usuarioRepository.findByEmailIgnoreCase(escaleiraUtil.normalizarEmail(email))
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Usuário não encontrado."
                    ));

            exigirAdministradorOuProprio(usuario);

            return converterParaDTO(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // ADMINISTRADOR ou o próprio usuário (sempre exige a senha atual)
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void alterarSenha(Long idUsuario, AlterarSenhaDTO alterarSenhaDTO) throws DefaultExceptionHandler {
        try {

            if (alterarSenhaDTO == null
                    || alterarSenhaDTO.getSenhaAtual() == null
                    || alterarSenhaDTO.getSenhaAtual().isBlank()) {

                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo senha atual é obrigatório."
                );
            }

            if (alterarSenhaDTO.getNovaSenha() == null
                    || alterarSenhaDTO.getNovaSenha().isBlank()) {

                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nova senha é obrigatório."
                );
            }

            UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Usuário não encontrado para alterar a senha."
                    ));

            exigirAdministradorOuProprio(usuario);

            if (!passwordEncoder.matches(alterarSenhaDTO.getSenhaAtual(), usuario.getSenha())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Senha atual incorreta."
                );
            }

            if (!escaleiraUtil.validarSenha(alterarSenhaDTO.getNovaSenha())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! A nova senha deve ter no mínimo 8 caracteres."
                );
            }

            usuario.setSenha(passwordEncoder.encode(alterarSenhaDTO.getNovaSenha()));
            usuarioRepository.save(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // A senha (hash) nunca sai na resposta
    private UsuarioDTO converterParaDTO(UsuarioEntity usuario) {
        return new UsuarioDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail(),
                null,
                usuario.getTipoUsuario(),
                usuario.getAtivo(),
                usuario.getCriadoEm(),
                usuario.getAtualizadoEm()
        );
    }

    // ---------- Controle de acesso ----------

    private Authentication autenticacaoAtual() throws DefaultExceptionHandler {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new DefaultExceptionHandler(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Operação Inválida! Não autenticado."
            );
        }

        return auth;
    }

    private boolean ehAdministrador(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> ROLE_ADMINISTRADOR.equals(a.getAuthority()));
    }

    private void exigirAdministrador() throws DefaultExceptionHandler {
        if (!ehAdministrador(autenticacaoAtual())) {
            throw new DefaultExceptionHandler(
                    HttpStatus.FORBIDDEN.value(),
                    "Operação Inválida! Acesso negado."
            );
        }
    }

    // O "name" da autenticação é o e-mail do usuário logado (definido no CustomUserDetailsService)
    private void exigirAdministradorOuProprio(UsuarioEntity alvo) throws DefaultExceptionHandler {
        Authentication auth = autenticacaoAtual();

        if (ehAdministrador(auth)) {
            return;
        }

        if (!alvo.getEmail().equalsIgnoreCase(auth.getName())) {
            throw new DefaultExceptionHandler(
                    HttpStatus.FORBIDDEN.value(),
                    "Operação Inválida! Acesso negado."
            );
        }
    }
}