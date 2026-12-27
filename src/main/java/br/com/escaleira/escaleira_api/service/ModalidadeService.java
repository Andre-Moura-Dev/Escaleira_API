package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.repository.ModalidadeRepository;
import br.com.escaleira.escaleira_api.dto.ModalidadeDTO;
import br.com.escaleira.escaleira_api.entity.ModalidadeEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.*;

import java.util.List;

@Service
public class ModalidadeService {

    @Autowired
    private ModalidadeRepository modalidadeRepository;

    public List<ModalidadeDTO> listarTodos() throws DefaultExceptionHandler {
        try {
            return modalidadeRepository.findAll()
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
    public ModalidadeDTO cadastrarModalidade(ModalidadeDTO modalidadeDTO) throws DefaultExceptionHandler {
        try {

            if (modalidadeDTO.getNome() == null || modalidadeDTO.getNome().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome é obrigatório."
                );
            }

            if (modalidadeDTO.getNome().length() > 80) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome deve ter no máximo 80 caracteres."
                );
            }

            if (modalidadeDTO.getDescricao() == null || modalidadeDTO.getDescricao().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo descrição é obrigatório."
                );
            }

            ModalidadeEntity modalidade = new ModalidadeEntity();

            modalidade.setNome(modalidadeDTO.getNome());
            modalidade.setDescricao(modalidadeDTO.getDescricao());
            modalidade.setAtivo(modalidadeDTO.getAtivo());

            ModalidadeEntity modalidadeSalva = modalidadeRepository.save(modalidade);

            return converterParaDTO(modalidadeSalva);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ModalidadeDTO atualizarModalidade(Long idModalidade, ModalidadeDTO modalidadeDTO) throws DefaultExceptionHandler {
        try {

            ModalidadeEntity modalidade = modalidadeRepository.findById(idModalidade)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Modalidade não encontrada para atualização."
                    ));

            if (modalidadeDTO.getNome() != null) {

                if (modalidadeDTO.getNome().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome é obrigatório."
                    );
                }

                if (modalidadeDTO.getNome().length() > 80) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome deve ter no máximo 80 caracteres."
                    );
                }

                modalidade.setNome(modalidadeDTO.getNome());
            }

            if (modalidadeDTO.getDescricao() != null) {

                if (modalidadeDTO.getDescricao().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo descrição é obrigatório."
                    );
                }

                modalidade.setDescricao(modalidadeDTO.getDescricao());
            }

            ModalidadeEntity modalidadeAtualizada = modalidadeRepository.save(modalidade);

            return converterParaDTO(modalidadeAtualizada);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarModalidade(Long idModalidade) throws DefaultExceptionHandler {
        try {

            ModalidadeEntity modalidade = modalidadeRepository.findById(idModalidade)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Modalidade não encontrada para deletar."
                    ));

            modalidadeRepository.delete(modalidade);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    public ModalidadeDTO buscarPorId(Long idModalidade) throws DefaultExceptionHandler {
        try {

            ModalidadeEntity modalidade = modalidadeRepository.findById(idModalidade)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Modalidade não encontrada."
                    ));

            return converterParaDTO(modalidade);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    private ModalidadeDTO converterParaDTO(ModalidadeEntity modalidade) {
        return new ModalidadeDTO(
                modalidade.getIdModalidade(),
                modalidade.getNome(),
                modalidade.getDescricao(),
                modalidade.getAtivo()
        );
    }
}
