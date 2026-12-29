package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.AgendamentoDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.AgendamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    @GetMapping(value = "/listar")
    public ResponseEntity<List<AgendamentoDTO>> listarTodos() throws DefaultExceptionHandler {
        List<AgendamentoDTO> listaAgendamentos = agendamentoService.listarTodos();
        return ResponseEntity.ok(listaAgendamentos);
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<AgendamentoDTO> cadastrarAgendamento(@RequestBody AgendamentoDTO request) throws DefaultExceptionHandler {
        AgendamentoDTO agendamento = agendamentoService.cadastrarAgendamento(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(agendamento.getIdAgendamento())
                .toUri();

        return ResponseEntity.ok().body(agendamento);
    }

    @PutMapping(value = "/atualizar/{idAgendamento}")
    public ResponseEntity<AgendamentoDTO> atualizarAgendamento(@PathVariable Long idAgendamento, @RequestBody AgendamentoDTO request) throws DefaultExceptionHandler {
        AgendamentoDTO agendamentoAtualizado = agendamentoService.atualizarAgendamento(idAgendamento, request);
        return ResponseEntity.ok().body(agendamentoAtualizado);
    }

    @DeleteMapping(value = "/deletar/{idAgendamento}")
    public ResponseEntity<Void> deletarAgendamento(@PathVariable Long idAgendamento) throws DefaultExceptionHandler {
        agendamentoService.deletarAgendamento(idAgendamento);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/buscar-por-id/{idAgendamento}")
    public ResponseEntity<AgendamentoDTO> buscarAgendamentoPorId(@PathVariable Long idAgendamento) throws DefaultExceptionHandler {
        AgendamentoDTO agendamento = agendamentoService.buscarPorId(idAgendamento);
        return ResponseEntity.ok(agendamento);
    }
}
