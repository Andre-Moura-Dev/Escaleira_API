package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.PlanoDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.PlanoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    @Autowired
    private PlanoService planoService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<PlanoDTO>> listarTodos() throws DefaultExceptionHandler {
        List<PlanoDTO> listaPlanos = planoService.listarTodos();
        return ResponseEntity.ok(listaPlanos);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<PlanoDTO> cadastrarPlano(@RequestBody PlanoDTO request) throws DefaultExceptionHandler {
        PlanoDTO plano = planoService.cadastrarPlano(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(plano.getIdPlano())
                .toUri();

        return ResponseEntity.created(location).body(plano);
    }

    @PutMapping(value = "/atualizar/{idPlano}")
    public ResponseEntity<PlanoDTO> atualizarPlano(@PathVariable Long idPlano, @RequestBody PlanoDTO request) throws DefaultExceptionHandler {
        PlanoDTO planoAtualizado = planoService.atualizarPlano(idPlano, request);
        return ResponseEntity.ok().body(planoAtualizado);
    }

    @DeleteMapping(value = "/deletar/{idPlano}")
    public ResponseEntity<Void> deletarPlano(@PathVariable Long idPlano) throws DefaultExceptionHandler {
        planoService.deletarPlano(idPlano);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idPlano}")
    public ResponseEntity<PlanoDTO> buscarPlanoPorId(@PathVariable Long idPlano) throws DefaultExceptionHandler {
        PlanoDTO plano = planoService.buscarPorId(idPlano);
        return ResponseEntity.ok(plano);
    }
}
