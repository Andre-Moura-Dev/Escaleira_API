package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.ConteudoDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.ConteudoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/conteudos")
public class ConteudoController {

    @Autowired
    private ConteudoService conteudoService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<ConteudoDTO>> listarTodos() throws DefaultExceptionHandler {
        List<ConteudoDTO> listaConteudos = conteudoService.listarTodos();
        return ResponseEntity.ok(listaConteudos);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<ConteudoDTO> cadastrarConteudo(@RequestBody ConteudoDTO request) throws DefaultExceptionHandler {
        ConteudoDTO conteudo = conteudoService.cadastrarConteudo(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(conteudo.getIdConteudo())
                .toUri();

        return ResponseEntity.created(location).body(conteudo);
    }

    @PutMapping(value = "/atualizar/{idConteudo}")
    public ResponseEntity<ConteudoDTO> atualizarConteudo(@PathVariable Long idConteudo, @RequestBody ConteudoDTO request) throws DefaultExceptionHandler {
        ConteudoDTO conteudoAtualizado = conteudoService.atualizarConteudo(idConteudo, request);
        return ResponseEntity.ok().body(conteudoAtualizado);
    }

    @DeleteMapping(value = "/deletar/{idConteudo}")
    public ResponseEntity<Void> deletarConteudo(@PathVariable Long idConteudo) throws DefaultExceptionHandler {
        conteudoService.deletarConteudo(idConteudo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idConteudo}")
    public ResponseEntity<ConteudoDTO> buscarConteudoPorId(@PathVariable Long idConteudo) throws DefaultExceptionHandler {
        ConteudoDTO conteudo = conteudoService.buscarPorId(idConteudo);
        return ResponseEntity.ok(conteudo);
    }
}