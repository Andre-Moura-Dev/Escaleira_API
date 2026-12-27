package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.ModalidadeDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.ModalidadeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/modalidades")
public class ModalidadeController {

    @Autowired
    private ModalidadeService modalidadeService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<ModalidadeDTO>> listarTodos() throws DefaultExceptionHandler {
        List<ModalidadeDTO> listaModalidades = modalidadeService.listarTodos();
        return ResponseEntity.ok(listaModalidades);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<ModalidadeDTO> cadastrarModalidade(@RequestBody ModalidadeDTO request) throws DefaultExceptionHandler {
        ModalidadeDTO modalidade = modalidadeService.cadastrarModalidade(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(modalidade.getIdModalidade())
                .toUri();

        return ResponseEntity.created(location).body(modalidade);
    }

    @PutMapping(value = "/atualizar/{idModalidade}")
    public ResponseEntity<ModalidadeDTO> atualizarModalidade(@PathVariable Long idModalidade, @RequestBody ModalidadeDTO request) throws DefaultExceptionHandler {
        ModalidadeDTO modalidadeAtualizada = modalidadeService.atualizarModalidade(idModalidade, request);
        return ResponseEntity.ok().body(modalidadeAtualizada);
    }

    @DeleteMapping(value = "/deletar/{idModalidade}")
    public ResponseEntity<Void> deletarModalidade(@PathVariable Long idModalidade) throws DefaultExceptionHandler {
        modalidadeService.deletarModalidade(idModalidade);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idModalidade}")
    public ResponseEntity<ModalidadeDTO> buscarModalidadePorId(@PathVariable Long idModalidade) throws DefaultExceptionHandler {
        ModalidadeDTO modalidade = modalidadeService.buscarPorId(idModalidade);
        return ResponseEntity.ok(modalidade);
    }
}
