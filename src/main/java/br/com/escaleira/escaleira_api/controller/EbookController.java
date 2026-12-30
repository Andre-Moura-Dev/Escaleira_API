package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.EbookDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.EbookService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ebooks")
public class EbookController {

    @Autowired
    private EbookService ebookService;

    // LISTAR TODOS
    @GetMapping(value = "/listar")
    public ResponseEntity<List<EbookDTO>> listarTodos()
            throws DefaultExceptionHandler {

        List<EbookDTO> listaEbooks = ebookService.listarTodos();

        return ResponseEntity.ok(listaEbooks);
    }

    // CADASTRAR EBOOK
    @PostMapping(value = "/cadastrar")
    public ResponseEntity<EbookDTO> cadastrarEbook(
            @RequestBody EbookDTO request
    ) throws DefaultExceptionHandler {

        EbookDTO ebook = ebookService.cadastrarEbook(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ebook.getIdEbook())
                .toUri();

        return ResponseEntity.created(location).body(ebook);
    }

    // ATUALIZAR EBOOK
    @PutMapping(value = "/atualizar/{idEbook}")
    public ResponseEntity<EbookDTO> atualizarEbook(
            @PathVariable Long idEbook,
            @RequestBody EbookDTO request
    ) throws DefaultExceptionHandler {

        EbookDTO ebookAtualizado = ebookService.atualizarEbook(
                idEbook, request
        );

        return ResponseEntity.ok().body(ebookAtualizado);
    }

    // DELETAR EBOOK
    @DeleteMapping(value = "/deletar/{idEbook}")
    public ResponseEntity<Void> deletarEbook(
            @PathVariable Long idEbook
    ) throws DefaultExceptionHandler {

        ebookService.deletarEbook(idEbook);

        return ResponseEntity.noContent().build();
    }

    // BUSCAR POR ID
    @GetMapping(value = "/buscar-por-id/{idEbook}")
    public ResponseEntity<EbookDTO> buscarEbookPorId(
            @PathVariable Long idEbook
    ) throws DefaultExceptionHandler {

        EbookDTO ebook = ebookService.buscarPorId(idEbook);

        return ResponseEntity.ok(ebook);
    }
}