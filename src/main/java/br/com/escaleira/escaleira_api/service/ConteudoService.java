package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.enums.EstadoConteudo;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.repository.ConteudoRepository;
import br.com.escaleira.escaleira_api.dto.ConteudoDTO;
import br.com.escaleira.escaleira_api.entity.ConteudoEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ConteudoService {

    @Autowired
    private ConteudoRepository conteudoRepository;

    public List<ConteudoDTO> listarTodos() throws DefaultExceptionHandler {
        try {
            return conteudoRepository.findAll()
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

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ConteudoDTO cadastrarConteudo(ConteudoDTO conteudoDTO) throws DefaultExceptionHandler {
        try {

            if (conteudoDTO.getTitulo() == null || conteudoDTO.getTitulo().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo título é obrigatório."
                );
            }

            if (conteudoDTO.getTitulo().length() > 180) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo título deve ter no máximo 180 caracteres."
                );
            }

            if (conteudoDTO.getSlug() == null || conteudoDTO.getSlug().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug é obrigatório."
                );
            }

            if (conteudoDTO.getSlug().length() > 200) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug deve ter no máximo 200 caracteres."
                );
            }

            if (conteudoDTO.getResumo() == null || conteudoDTO.getResumo().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo resumo é obrigatório."
                );
            }

            if (conteudoDTO.getConteudo() == null || conteudoDTO.getConteudo().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo conteúdo é obrigatório."
                );
            }

            if (conteudoDTO.getConteudos() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo conteudos é obrigatório."
                );
            }

            ConteudoEntity conteudo = new ConteudoEntity();
            OffsetDateTime agora = OffsetDateTime.now();

            conteudo.setTitulo(conteudoDTO.getTitulo());
            conteudo.setSlug(conteudoDTO.getSlug());
            conteudo.setResumo(conteudoDTO.getResumo());
            conteudo.setConteudo(conteudoDTO.getConteudo());
            conteudo.setImagemUrl(conteudoDTO.getImagemUrl());
            conteudo.setEstadoConteudos(EstadoConteudo.OCULTO);
            conteudo.setDataPublicacao(conteudoDTO.getDataPublicacao());
            conteudo.setCriadoEm(agora);
            conteudo.setAtualizadoEm(agora);

            ConteudoEntity conteudoSalvo = conteudoRepository.save(conteudo);

            return converterParaDTO(conteudoSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ConteudoDTO atualizarConteudo(Long idConteudo, ConteudoDTO conteudoDTO) throws DefaultExceptionHandler {
        try {

            ConteudoEntity conteudo = conteudoRepository.findById(idConteudo)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Conteúdo não encontrado para atualização."
                    ));

            if (conteudoDTO.getTitulo() != null) {

                if (conteudoDTO.getTitulo().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo título é obrigatório."
                    );
                }

                if (conteudoDTO.getTitulo().length() > 180) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo título deve ter no máximo 180 caracteres."
                    );
                }

                conteudo.setTitulo(conteudoDTO.getTitulo());
            }

            if (conteudoDTO.getSlug() != null) {

                if (conteudoDTO.getSlug().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug é obrigatório."
                    );
                }

                if (conteudoDTO.getSlug().length() > 200) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug deve ter no máximo 200 caracteres."
                    );
                }

                conteudo.setSlug(conteudoDTO.getSlug());
            }

            if (conteudoDTO.getResumo() != null) {

                if (conteudoDTO.getResumo().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo resumo é obrigatório."
                    );
                }

                conteudo.setResumo(conteudoDTO.getResumo());
            }

            if (conteudoDTO.getConteudo() != null) {

                if (conteudoDTO.getConteudo().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo conteúdo é obrigatório."
                    );
                }

                conteudo.setConteudo(conteudoDTO.getConteudo());
            }

            if (conteudoDTO.getImagemUrl() != null) {
                conteudo.setImagemUrl(conteudoDTO.getImagemUrl());
            }

            if (conteudoDTO.getConteudos() != null) {
                conteudo.setEstadoConteudos(conteudoDTO.getConteudos());
            }

            if (conteudoDTO.getDataPublicacao() != null) {
                conteudo.setDataPublicacao(conteudoDTO.getDataPublicacao());
            }

            conteudo.setAtualizadoEm(OffsetDateTime.now());

            ConteudoEntity conteudoAtualizado = conteudoRepository.save(conteudo);

            return converterParaDTO(conteudoAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarConteudo(Long idConteudo) throws DefaultExceptionHandler {
        try {

            ConteudoEntity conteudo = conteudoRepository.findById(idConteudo)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Conteúdo não encontrado para deletar."
                    ));

            conteudoRepository.delete(conteudo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    public ConteudoDTO buscarPorId(Long idConteudo) throws DefaultExceptionHandler {
        try {

            ConteudoEntity conteudo = conteudoRepository.findById(idConteudo)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Conteúdo não encontrado."
                    ));

            return converterParaDTO(conteudo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    private ConteudoDTO converterParaDTO(ConteudoEntity conteudo) {
        return ConteudoDTO.builder()
                .idConteudo(conteudo.getIdConteudo())
                .titulo(conteudo.getTitulo())
                .slug(conteudo.getSlug())
                .resumo(conteudo.getResumo())
                .conteudo(conteudo.getConteudo())
                .imagemUrl(conteudo.getImagemUrl())
                .conteudos(conteudo.getEstadoConteudos())
                .dataPublicacao(conteudo.getDataPublicacao())
                .criadoEm(conteudo.getCriadoEm())
                .atualizadoEm(conteudo.getAtualizadoEm())
                .build();
    }
}