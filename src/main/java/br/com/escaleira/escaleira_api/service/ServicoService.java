package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.ServicoDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.entity.ServicoEntity;
import br.com.escaleira.escaleira_api.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.*;

import java.util.List;

@Service
public class ServicoService {

    @Autowired
    private ServicoRepository servicoRepository;

    public List<ServicoDTO> listarTodos() throws DefaultExceptionHandler {
        try {
            return servicoRepository.findAll()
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
    public ServicoDTO cadastrarServico(ServicoDTO servicoDTO) throws DefaultExceptionHandler {
        try {

            if (servicoDTO.getNome() == null || servicoDTO.getNome().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome é obrigatório."
                );
            }

            if (servicoDTO.getNome().length() > 120) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome deve ter no mínimo 120 caracteres."
                );
            }

            if (servicoDTO.getSlug() == null || servicoDTO.getSlug().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug é obrigatório."
                );
            }

            if (servicoDTO.getSlug().length() > 140) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo slug deve ter no mínimo 140 caracteres."
                );
            }

            if (servicoDTO.getDescricao() == null || servicoDTO.getDescricao().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo descrição é obrigatório."
                );
            }

            if (servicoDTO.getOrdemExibicao() < 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo Ordem de Exibição não pode ser negativo."
                );
            }

            ServicoEntity servico = new ServicoEntity();

            servico.setNome(servicoDTO.getNome());
            servico.setSlug(servicoDTO.getSlug());
            servico.setDescricao(servicoDTO.getDescricao());
            servico.setAtivo(servicoDTO.getAtivo());
            servico.setOrdemExibicao(servicoDTO.getOrdemExibicao());

            ServicoEntity servicoSalvo = servicoRepository.save(servico);

            return converterParaDTO(servicoSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public ServicoDTO atualizarServico(Long idServico, ServicoDTO servicoDTO) throws DefaultExceptionHandler {

        try {

            ServicoEntity servico = servicoRepository.findById(idServico)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Serviço não encontrado para atualização."
                    ));

            if (servicoDTO.getNome() != null) {

                if (servicoDTO.getNome().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome é obrigatório."
                    );
                }

                if (servicoDTO.getNome().length() > 120) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome deve ter no mínimo 120 caracteres."
                    );
                }

                servico.setNome(servicoDTO.getNome());
            }

            if (servicoDTO.getSlug() != null) {

                if (servicoDTO.getSlug().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug é obrigatório."
                    );
                }

                if (servicoDTO.getSlug().length() > 140) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo slug deve ter no mínimo 140 caracteres."
                    );
                }

                servico.setSlug(servicoDTO.getSlug());
            }

            if (servicoDTO.getDescricao() != null) {

                if (servicoDTO.getDescricao().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo descrição é obrigatório."
                    );
                }

                servico.setDescricao(servicoDTO.getDescricao());
            }

            if (servicoDTO.getAtivo() != null) {
                servico.setAtivo(servicoDTO.getAtivo());
            }

            if (servicoDTO.getOrdemExibicao() != null) {

                if (servicoDTO.getOrdemExibicao() < 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo Ordem de Exibição não pode ser negativo."
                    );
                }
                servico.setOrdemExibicao(servicoDTO.getOrdemExibicao());
            }

            ServicoEntity servicoAtualizado = servicoRepository.save(servico);

            return converterParaDTO(servicoAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarServico(Long idServico) throws DefaultExceptionHandler {
        try {

            ServicoEntity servico = servicoRepository.findById(idServico)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Serviço não encontrado para deletar."
                    ));

            servicoRepository.delete(servico);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    public ServicoDTO buscarPorId(Long idServico) throws DefaultExceptionHandler {
        try {

            ServicoEntity servico = servicoRepository.findById(idServico)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Serviço não encontrado."
                    ));

            return converterParaDTO(servico);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    private ServicoDTO converterParaDTO(ServicoEntity servico) {
        return new ServicoDTO(
                servico.getIdServico(),
                servico.getNome(),
                servico.getSlug(),
                servico.getDescricao(),
                servico.getAtivo(),
                servico.getOrdemExibicao(),
                servico.getCriadoEm(),
                servico.getAtualizadoEm()
        );
    }
}
