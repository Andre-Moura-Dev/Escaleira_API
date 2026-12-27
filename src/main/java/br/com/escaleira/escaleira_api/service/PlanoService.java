package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.PlanoDTO;
import br.com.escaleira.escaleira_api.entity.PlanoEntity;
import br.com.escaleira.escaleira_api.entity.ServicoEntity;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.repository.PlanoRepository;
import br.com.escaleira.escaleira_api.repository.ServicoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PlanoService {

    @Autowired
    private PlanoRepository planoRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Transactional(readOnly = true)
    public List<PlanoDTO> listarTodos() throws DefaultExceptionHandler {
        try {

            return planoRepository.findAll()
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

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PlanoDTO cadastrarPlano(PlanoDTO planoDTO) throws DefaultExceptionHandler {
        try {

            // Validação do serviço
            if (planoDTO.getIdServico() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Serviço é obrigatório."
                );
            }

            // Validação do nome
            if (planoDTO.getNome() == null || planoDTO.getNome().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome é obrigatório."
                );
            }

            if (planoDTO.getNome().length() > 120) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome deve ter no máximo 120 caracteres."
                );
            }

            // Validação da descrição
            if (planoDTO.getDescricao() == null || planoDTO.getDescricao().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo descrição é obrigatório."
                );
            }

            // Validação da duração
            if (planoDTO.getDuracaoMeses() == null || planoDTO.getDuracaoMeses() <= 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! A duração deve ser maior que zero."
                );
            }

            // Validação do preço
            if (planoDTO.getPreco() == null ||
                    planoDTO.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! O preço deve ser maior que zero."
                );
            }

            // Validação da ordem de exibição
            if (planoDTO.getOrdemExibicao() != null &&
                    planoDTO.getOrdemExibicao() < 0) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! A ordem de exibição não pode ser negativa."
                );
            }

            // Busca do serviço
            ServicoEntity servico = servicoRepository.findById(planoDTO.getIdServico())
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Serviço não encontrado."
                    ));

            // Criação do plano
            PlanoEntity plano = new PlanoEntity();

            plano.setServico(servico);
            plano.setNome(planoDTO.getNome());
            plano.setDescricao(planoDTO.getDescricao());
            plano.setDuracaoMeses(planoDTO.getDuracaoMeses());
            plano.setPreco(planoDTO.getPreco());

            plano.setAtivo(
                    planoDTO.getAtivo() != null ? planoDTO.getAtivo() : true
            );

            plano.setOrdemExibicao(
                    planoDTO.getOrdemExibicao() != null ? planoDTO.getOrdemExibicao() : 0
            );

            PlanoEntity planoSalvo = planoRepository.save(plano);

            return converterParaDTO(planoSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public PlanoDTO atualizarPlano(Long idPlano, PlanoDTO planoDTO) throws DefaultExceptionHandler {
        try {

            // Busca do plano
            PlanoEntity plano = planoRepository.findById(idPlano)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Plano não encontrado para atualização."
                    ));

            // Validação e atualização do nome
            if (planoDTO.getNome() != null) {

                if (planoDTO.getNome().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome não pode ser vazio."
                    );
                }

                if (planoDTO.getNome().length() > 120) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome deve ter no máximo 120 caracteres."
                    );
                }

                plano.setNome(planoDTO.getNome());
            }

            // Validação e atualização da descrição
            if (planoDTO.getDescricao() != null) {

                if (planoDTO.getDescricao().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo descrição não pode ser vazio."
                    );
                }

                plano.setDescricao(planoDTO.getDescricao());
            }

            // Validação e atualização da duração
            if (planoDTO.getDuracaoMeses() != null) {

                if (planoDTO.getDuracaoMeses() <= 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! A duração deve ser maior que zero."
                    );
                }

                plano.setDuracaoMeses(planoDTO.getDuracaoMeses());
            }

            // Validação e atualização do preço
            if (planoDTO.getPreco() != null) {

                if (planoDTO.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! O preço deve ser maior que zero."
                    );
                }

                plano.setPreco(planoDTO.getPreco());
            }

            // Validação e atualização do status
            if (planoDTO.getAtivo() != null) {
                plano.setAtivo(planoDTO.getAtivo());
            }

            // Validação e atualização da ordem de exibição
            if (planoDTO.getOrdemExibicao() != null) {

                if (planoDTO.getOrdemExibicao() < 0) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! A ordem de exibição não pode ser negativa."
                    );
                }

                plano.setOrdemExibicao(planoDTO.getOrdemExibicao());
            }

            // Atualização do serviço, caso informado
            if (planoDTO.getIdServico() != null) {

                ServicoEntity servico = servicoRepository.findById(planoDTO.getIdServico())
                        .orElseThrow(() -> new DefaultExceptionHandler(
                                HttpStatus.NOT_FOUND.value(),
                                "Operação Inválida! Serviço não encontrado."
                        ));

                plano.setServico(servico);
            }

            PlanoEntity planoAtualizado = planoRepository.save(plano);

            return converterParaDTO(planoAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarPlano(Long idPlano) throws DefaultExceptionHandler {
        try {

            PlanoEntity plano = planoRepository.findById(idPlano)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Plano não encontrado para exclusão."
                    ));

            planoRepository.delete(plano);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    @Transactional(readOnly = true)
    public PlanoDTO buscarPorId(Long idPlano) throws DefaultExceptionHandler {
        try {

            PlanoEntity plano = planoRepository.findById(idPlano)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Plano não encontrado."
                    ));

            return converterParaDTO(plano);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    private PlanoDTO converterParaDTO(PlanoEntity plano) {

        return PlanoDTO.builder()
                .idPlano(plano.getIdPlano())
                .idServico(plano.getServico().getIdServico())
                .nome(plano.getNome())
                .descricao(plano.getDescricao())
                .duracaoMeses(plano.getDuracaoMeses())
                .preco(plano.getPreco())
                .ativo(plano.getAtivo())
                .ordemExibicao(plano.getOrdemExibicao())
                .criadoEm(plano.getCriadoEm())
                .atualizadoEm(plano.getAtualizadoEm())
                .build();
    }
}