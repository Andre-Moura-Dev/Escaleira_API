package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.AlterarSenhaDTO;
import br.com.escaleira.escaleira_api.dto.UsuarioDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<UsuarioDTO>> listarTodos() throws DefaultExceptionHandler {
        List<UsuarioDTO> listaUsuarios = usuarioService.listarTodos();
        return ResponseEntity.ok(listaUsuarios);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<UsuarioDTO> cadastrarUsuario(@RequestBody UsuarioDTO request) throws DefaultExceptionHandler {
        UsuarioDTO usuario = usuarioService.cadastrarUsuario(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(usuario.getIdUsuario())
                .toUri();

        return ResponseEntity.created(location).body(usuario);
    }

    @PutMapping(value = "/atualizar/{idUsuario}")
    public ResponseEntity<UsuarioDTO> atualizarUsuario(@PathVariable Long idUsuario, @RequestBody UsuarioDTO request) throws DefaultExceptionHandler {
        UsuarioDTO usuarioAtualizado = usuarioService.atualizarUsuario(idUsuario, request);
        return ResponseEntity.ok().body(usuarioAtualizado);
    }

    @DeleteMapping(value = "/deletar/{idUsuario}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long idUsuario) throws DefaultExceptionHandler {
        usuarioService.deletarUsuario(idUsuario);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idUsuario}")
    public ResponseEntity<UsuarioDTO> buscarUsuarioPorId(@PathVariable Long idUsuario) throws DefaultExceptionHandler {
        UsuarioDTO usuario = usuarioService.buscarPorId(idUsuario);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping(value = "/buscar-por-email/{email}")
    public ResponseEntity<UsuarioDTO> buscarUsuarioPorEmail(@PathVariable String email) throws DefaultExceptionHandler {
        UsuarioDTO usuario = usuarioService.buscarPorEmail(email);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping(value = "/alterar-senha/{idUsuario}")
    public ResponseEntity<UsuarioDTO> alterarSenha(@PathVariable Long idUsuario, @RequestBody AlterarSenhaDTO request) throws DefaultExceptionHandler {
        usuarioService.alterarSenha(idUsuario, request);
        return ResponseEntity.noContent().build();
    }
}
