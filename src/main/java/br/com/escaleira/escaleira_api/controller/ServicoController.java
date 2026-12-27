package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.ServicoDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.ServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    @Autowired
    private ServicoService servicoService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<ServicoDTO>> listarTodos() throws DefaultExceptionHandler {
        List<ServicoDTO> listaServicos = servicoService.listarTodos();
        return ResponseEntity.ok(listaServicos);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<ServicoDTO> cadastrarServico(@RequestBody ServicoDTO request) throws DefaultExceptionHandler {
        ServicoDTO servico = servicoService.cadastrarServico(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(servico.getIdServico())
                .toUri();

        return ResponseEntity.created(location).body(servico);
    }

    @PutMapping(value = "/atualizar/{idServico}")
    public ResponseEntity<ServicoDTO> atualizarServico(@PathVariable Long idServico, @RequestBody ServicoDTO request) throws DefaultExceptionHandler {
        ServicoDTO servicoAtualizado = servicoService.atualizarServico(idServico, request);
        return ResponseEntity.ok().body(servicoAtualizado);
    }

    @DeleteMapping(value = "/deletar/{idServico}")
    public ResponseEntity<Void> deletarServico(@PathVariable Long idServico) throws DefaultExceptionHandler {
        servicoService.deletarServico(idServico);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idServico}")
    public ResponseEntity<ServicoDTO> buscarServicoPorId(@PathVariable Long idServico) throws DefaultExceptionHandler {
        ServicoDTO servico = servicoService.buscarPorId(idServico);
        return ResponseEntity.ok(servico);
    }
}
