package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.EbookDTO;
import br.com.escaleira.escaleira_api.entity.EbookEntity;
import br.com.escaleira.escaleira_api.enums.CategoriaEbook;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.repository.EbookRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EbookService {

    @Autowired
    private EbookRepository ebookRepository;

    // LISTAR TODOS
    @Transactional(readOnly = true)
    public List<EbookDTO> listarTodos() throws DefaultExceptionHandler {
        try {

            return ebookRepository.findAll()
                    .stream()
                    .map(this::converterParaDTO)
                    .toList();

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // CADASTRAR EBOOK
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public EbookDTO cadastrarEbook(EbookDTO ebookDTO) throws DefaultExceptionHandler {
        try {

            // Validação do título
            if (ebookDTO.getTitulo() == null || ebookDTO.getTitulo().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo título é obrigatório."
                );
            }

            if (ebookDTO.getTitulo().length() > 150) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo título deve ter no máximo 150 caracteres."
                );
            }

            // Validação do slug
            if (ebookDTO.getSlug() == null || ebookDTO.getSlug().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug é obrigatório."
                );
            }

            if (ebookDTO.getSlug().length() > 180) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug deve ter no máximo 180 caracteres."
                );
            }

            if (ebookRepository.existsBySlugIgnoreCase(ebookDTO.getSlug())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Já existe um ebook cadastrado com este slug."
                );
            }

            // Validação da descrição
            if (ebookDTO.getDescricao() == null || ebookDTO.getDescricao().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo descrição é obrigatório."
                );
            }

            // Validação da categoria
            if (ebookDTO.getCategoriaEbook() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Categoria do ebook é obrigatória."
                );
            }

            // Validação do preço
            if (ebookDTO.getPreco() == null ||
                    ebookDTO.getPreco().compareTo(BigDecimal.ZERO) < 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! O preço não pode ser negativo ou nulo."
                );
            }

            // Validação da capa
            if (ebookDTO.getCapaUrl() == null || ebookDTO.getCapaUrl().length == 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! A capa do ebook é obrigatória."
                );
            }

            // Validação do arquivo
            if (ebookDTO.getArquivoUrl() == null || ebookDTO.getArquivoUrl().length == 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! O arquivo do ebook é obrigatório."
                );
            }

            // Criação do ebook
            EbookEntity ebook = new EbookEntity();

            ebook.setTitulo(ebookDTO.getTitulo());
            ebook.setSlug(ebookDTO.getSlug());
            ebook.setDescricao(ebookDTO.getDescricao());
            ebook.setCategoriaEbook(CategoriaEbook.NUTRICAO);
            ebook.setPreco(ebookDTO.getPreco());
            ebook.setCapaUrl(ebookDTO.getCapaUrl());
            ebook.setArquivoUrl(ebookDTO.getArquivoUrl());

            ebook.setAtivo(
                    ebookDTO.getAtivo() != null ? ebookDTO.getAtivo() : true
            );

            EbookEntity ebookSalvo = ebookRepository.save(ebook);

            return converterParaDTO(ebookSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // ATUALIZAR EBOOK
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public EbookDTO atualizarEbook(Long idEbook, EbookDTO ebookDTO)
            throws DefaultExceptionHandler {
        try {

            // Busca do ebook
            EbookEntity ebook = ebookRepository.findById(idEbook)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Ebook não encontrado para atualização."
                    ));

            // Validação e atualização do título
            if (ebookDTO.getTitulo() != null) {

                if (ebookDTO.getTitulo().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo título não pode ser vazio."
                    );
                }

                if (ebookDTO.getTitulo().length() > 150) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo título deve ter no máximo 150 caracteres."
                    );
                }

                ebook.setTitulo(ebookDTO.getTitulo());
            }

            // Validação e atualização do slug
            if (ebookDTO.getSlug() != null) {

                if (ebookDTO.getSlug().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug não pode ser vazio."
                    );
                }

                if (ebookDTO.getSlug().length() > 180) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug deve ter no máximo 180 caracteres."
                    );
                }

                if (!ebookDTO.getSlug().equalsIgnoreCase(ebook.getSlug()) &&
                        ebookRepository.existsBySlugIgnoreCaseAndIdEbookNot(
                                ebookDTO.getSlug(), idEbook
                        )) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Já existe um ebook cadastrado com este slug."
                    );
                }

                ebook.setSlug(ebookDTO.getSlug());
            }

            // Validação e atualização da descrição
            if (ebookDTO.getDescricao() != null) {

                if (ebookDTO.getDescricao().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo descrição não pode ser vazio."
                    );
                }

                ebook.setDescricao(ebookDTO.getDescricao());
            }

            // Atualização da categoria
            if (ebookDTO.getCategoriaEbook() != null) {
                ebook.setCategoriaEbook(ebookDTO.getCategoriaEbook());
            }

            // Validação e atualização do preço
            if (ebookDTO.getPreco() != null) {

                if (ebookDTO.getPreco().compareTo(BigDecimal.ZERO) < 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! O preço não pode ser negativo."
                    );
                }

                ebook.setPreco(ebookDTO.getPreco());
            }

            // Atualização da capa
            if (ebookDTO.getCapaUrl() != null) {

                if (ebookDTO.getCapaUrl().length == 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! A capa do ebook não pode estar vazia."
                    );
                }

                ebook.setCapaUrl(ebookDTO.getCapaUrl());
            }

            // Atualização do arquivo
            if (ebookDTO.getArquivoUrl() != null) {

                if (ebookDTO.getArquivoUrl().length == 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! O arquivo do ebook não pode estar vazio."
                    );
                }

                ebook.setArquivoUrl(ebookDTO.getArquivoUrl());
            }

            // Atualização do status
            if (ebookDTO.getAtivo() != null) {
                ebook.setAtivo(ebookDTO.getAtivo());
            }

            EbookEntity ebookAtualizado = ebookRepository.save(ebook);

            return converterParaDTO(ebookAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // DELETAR EBOOK
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarEbook(Long idEbook) throws DefaultExceptionHandler {
        try {

            EbookEntity ebook = ebookRepository.findById(idEbook)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Ebook não encontrado para exclusão."
                    ));

            ebookRepository.delete(ebook);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // BUSCAR POR ID
    @Transactional(readOnly = true)
    public EbookDTO buscarPorId(Long idEbook) throws DefaultExceptionHandler {
        try {

            EbookEntity ebook = ebookRepository.findById(idEbook)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Ebook não encontrado."
                    ));

            return converterParaDTO(ebook);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // CONVERTER PARA DTO
    private EbookDTO converterParaDTO(EbookEntity ebook) {

        return EbookDTO.builder()
                .idEbook(ebook.getIdEbook())
                .titulo(ebook.getTitulo())
                .slug(ebook.getSlug())
                .descricao(ebook.getDescricao())
                .categoriaEbook(ebook.getCategoriaEbook())
                .preco(ebook.getPreco())
                .capaUrl(ebook.getCapaUrl())
                .arquivoUrl(ebook.getArquivoUrl())
                .ativo(ebook.getAtivo())
                .criadoEm(ebook.getCriadoEm())
                .atualizadoEm(ebook.getAtualizadoEm())
                .build();
    }
}