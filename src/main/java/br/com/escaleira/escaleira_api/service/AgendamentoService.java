package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.AgendamentoDTO;
import br.com.escaleira.escaleira_api.entity.AgendamentoEntity;
import br.com.escaleira.escaleira_api.entity.ServicoEntity;
import br.com.escaleira.escaleira_api.entity.PlanoEntity;
import br.com.escaleira.escaleira_api.entity.ModalidadeEntity;
import br.com.escaleira.escaleira_api.enums.StatusAgendamento;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.repository.AgendamentoRepository;
import br.com.escaleira.escaleira_api.repository.ServicoRepository;
import br.com.escaleira.escaleira_api.repository.PlanoRepository;
import br.com.escaleira.escaleira_api.repository.ModalidadeRepository;
import br.com.escaleira.escaleira_api.utils.EscaleiraUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private PlanoRepository planoRepository;

    @Autowired
    private ModalidadeRepository modalidadeRepository;

    @Autowired
    private EscaleiraUtil escaleiraUtil;

    @Transactional(readOnly = true)
    public List<AgendamentoDTO> listarTodos() throws DefaultExceptionHandler {
        try {

            return agendamentoRepository.findAll()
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

    // CADASTRAR AGENDAMENTO
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public AgendamentoDTO cadastrarAgendamento(AgendamentoDTO agendamentoDTO)
            throws DefaultExceptionHandler {
        try {

            // Validação do serviço
            if (agendamentoDTO.getIdServico() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Serviço é obrigatório."
                );
            }

            // Validação do plano
            if (agendamentoDTO.getIdPlano() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Plano é obrigatório."
                );
            }

            // Validação da modalidade
            if (agendamentoDTO.getIdModalidade() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Modalidade é obrigatória."
                );
            }

            // Validação do nome do cliente
            if (agendamentoDTO.getNomeCliente() == null ||
                    agendamentoDTO.getNomeCliente().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome cliente é obrigatório."
                );
            }

            if (agendamentoDTO.getNomeCliente().length() > 150) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo nome cliente deve ter no máximo 150 caracteres."
                );
            }

            // Validação do e-mail
            if (agendamentoDTO.getEmail() == null ||
                    agendamentoDTO.getEmail().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo e-mail é obrigatório."
                );
            }

            String email = escaleiraUtil.normalizarEmail(agendamentoDTO.getEmail());

            if (email.length() > 180) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo e-mail deve ter no máximo 180 caracteres."
                );
            }

            if (!escaleiraUtil.validarEmail(email)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Por favor, informe um formato de e-mail correto."
                );
            }

            if (agendamentoRepository.existsByEmailIgnoreCase(email)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Já existe um agendamento com este e-mail."
                );
            }

            // Validação do telefone
            if (agendamentoDTO.getTelefone() == null ||
                    agendamentoDTO.getTelefone().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo telefone é obrigatório."
                );
            }

            String telefone = escaleiraUtil.normalizarTelefone(
                    agendamentoDTO.getTelefone()
            );

            if (telefone.length() > 30) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo telefone deve ter no máximo 30 caracteres."
                );
            }

            if (!escaleiraUtil.validarTelefone(telefone)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Por favor, informe um formato correto de telefone."
                );
            }

            if (agendamentoRepository.existsByTelefoneIgnoreCase(telefone)) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Já existe um agendamento com este telefone."
                );
            }

            // Validação da data
            if (agendamentoDTO.getDataAgendamento() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Data do agendamento é obrigatória."
                );
            }

            // Validação do horário
            if (agendamentoDTO.getHorarioAgendamento() == null) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Horário do agendamento é obrigatório."
                );
            }

            // Validação das observações
            if (agendamentoDTO.getObservacoes() == null ||
                    agendamentoDTO.getObservacoes().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo observações é obrigatório."
                );
            }

            // Busca do serviço
            ServicoEntity servico = servicoRepository.findById(
                    agendamentoDTO.getIdServico()
            ).orElseThrow(() -> new DefaultExceptionHandler(
                    HttpStatus.NOT_FOUND.value(),
                    "Operação Inválida! Serviço não encontrado."
            ));

            // Busca do plano
            PlanoEntity plano = planoRepository.findById(
                    agendamentoDTO.getIdPlano()
            ).orElseThrow(() -> new DefaultExceptionHandler(
                    HttpStatus.NOT_FOUND.value(),
                    "Operação Inválida! Plano não encontrado."
            ));

            // Busca da modalidade
            ModalidadeEntity modalidade = modalidadeRepository.findById(
                    agendamentoDTO.getIdModalidade()
            ).orElseThrow(() -> new DefaultExceptionHandler(
                    HttpStatus.NOT_FOUND.value(),
                    "Operação Inválida! Modalidade não encontrada."
            ));

            // Criação do agendamento
            AgendamentoEntity agendamento = new AgendamentoEntity();

            agendamento.setServico(servico);
            agendamento.setPlano(plano);
            agendamento.setModalidade(modalidade);
            agendamento.setNomeCliente(agendamentoDTO.getNomeCliente());
            agendamento.setEmail(email);
            agendamento.setTelefone(telefone);
            agendamento.setDataAgendamento(agendamentoDTO.getDataAgendamento());
            agendamento.setHorarioAgendamento(agendamentoDTO.getHorarioAgendamento());
            agendamento.setObservacoes(agendamentoDTO.getObservacoes());

            agendamento.setStatusAgendamento(
                    agendamentoDTO.getStatusAgendamentos() != null
                            ? agendamentoDTO.getStatusAgendamentos()
                            : StatusAgendamento.PENDENTE
            );

            AgendamentoEntity agendamentoSalvo =
                    agendamentoRepository.save(agendamento);

            return converterParaDTO(agendamentoSalvo);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // ATUALIZAR AGENDAMENTO
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public AgendamentoDTO atualizarAgendamento(
            Long idAgendamento,
            AgendamentoDTO agendamentoDTO
    ) throws DefaultExceptionHandler {
        try {

            // Busca do agendamento
            AgendamentoEntity agendamento = agendamentoRepository.findById(idAgendamento)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Agendamento não encontrado para atualização."
                    ));

            // Validação e atualização do nome
            if (agendamentoDTO.getNomeCliente() != null) {

                if (agendamentoDTO.getNomeCliente().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome cliente não pode ser vazio."
                    );
                }

                if (agendamentoDTO.getNomeCliente().length() > 150) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo nome cliente deve ter no máximo 150 caracteres."
                    );
                }

                agendamento.setNomeCliente(agendamentoDTO.getNomeCliente());
            }

            // Validação e atualização do e-mail
            if (agendamentoDTO.getEmail() != null) {

                if (agendamentoDTO.getEmail().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo e-mail não pode ser vazio."
                    );
                }

                String email = escaleiraUtil.normalizarEmail(
                        agendamentoDTO.getEmail()
                );

                if (email.length() > 180) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo e-mail deve ter no máximo 180 caracteres."
                    );
                }

                if (!escaleiraUtil.validarEmail(email)) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Por favor, informe um formato de e-mail correto."
                    );
                }

                if (!email.equalsIgnoreCase(agendamento.getEmail()) &&
                        agendamentoRepository.existsByEmailIgnoreCaseAndIdAgendamentoNot(
                                email, idAgendamento
                        )) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Já existe um agendamento com este e-mail."
                    );
                }

                agendamento.setEmail(email);
            }

            // Validação e atualização do telefone
            if (agendamentoDTO.getTelefone() != null) {

                if (agendamentoDTO.getTelefone().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo telefone não pode ser vazio."
                    );
                }

                String telefone = escaleiraUtil.normalizarTelefone(
                        agendamentoDTO.getTelefone()
                );

                if (telefone.length() > 30) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo telefone deve ter no máximo 30 caracteres."
                    );
                }

                if (!escaleiraUtil.validarTelefone(telefone)) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Por favor, informe um formato correto de telefone."
                    );
                }

                if (!telefone.equalsIgnoreCase(agendamento.getTelefone()) &&
                        agendamentoRepository.existsByTelefoneIgnoreCaseAndIdAgendamentoNot(
                                telefone, idAgendamento
                        )) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Já existe um agendamento com este telefone."
                    );
                }

                agendamento.setTelefone(telefone);
            }

            // Validação e atualização da data
            if (agendamentoDTO.getDataAgendamento() != null) {
                agendamento.setDataAgendamento(
                        agendamentoDTO.getDataAgendamento()
                );
            }

            // Validação e atualização do horário
            if (agendamentoDTO.getHorarioAgendamento() != null) {
                agendamento.setHorarioAgendamento(
                        agendamentoDTO.getHorarioAgendamento()
                );
            }

            // Validação e atualização das observações
            if (agendamentoDTO.getObservacoes() != null) {

                if (agendamentoDTO.getObservacoes().isBlank()) {
                    throw new DefaultExceptionHandler(
                            HttpStatus.BAD_REQUEST.value(),
                            "Operação Inválida! Campo observações não pode ser vazio."
                    );
                }

                agendamento.setObservacoes(agendamentoDTO.getObservacoes());
            }

            // Atualização do serviço
            if (agendamentoDTO.getIdServico() != null) {

                ServicoEntity servico = servicoRepository.findById(
                        agendamentoDTO.getIdServico()
                ).orElseThrow(() -> new DefaultExceptionHandler(
                        HttpStatus.NOT_FOUND.value(),
                        "Operação Inválida! Serviço não encontrado."
                ));

                agendamento.setServico(servico);
            }

            // Atualização do plano
            if (agendamentoDTO.getIdPlano() != null) {

                PlanoEntity plano = planoRepository.findById(
                        agendamentoDTO.getIdPlano()
                ).orElseThrow(() -> new DefaultExceptionHandler(
                        HttpStatus.NOT_FOUND.value(),
                        "Operação Inválida! Plano não encontrado."
                ));

                agendamento.setPlano(plano);
            }

            // Atualização da modalidade
            if (agendamentoDTO.getIdModalidade() != null) {

                ModalidadeEntity modalidade = modalidadeRepository.findById(
                        agendamentoDTO.getIdModalidade()
                ).orElseThrow(() -> new DefaultExceptionHandler(
                        HttpStatus.NOT_FOUND.value(),
                        "Operação Inválida! Modalidade não encontrada."
                ));

                agendamento.setModalidade(modalidade);
            }

            // Atualização do status
            if (agendamentoDTO.getStatusAgendamentos() != null) {
                agendamento.setStatusAgendamento(
                        agendamentoDTO.getStatusAgendamentos()
                );
            }

            AgendamentoEntity agendamentoAtualizado =
                    agendamentoRepository.save(agendamento);

            return converterParaDTO(agendamentoAtualizado);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    // DELETAR AGENDAMENTO
    @Transactional(rollbackFor = DefaultExceptionHandler.class)
    public void deletarAgendamento(Long idAgendamento)
            throws DefaultExceptionHandler {
        try {

            AgendamentoEntity agendamento = agendamentoRepository.findById(idAgendamento)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Agendamento não encontrado para exclusão."
                    ));

            agendamentoRepository.delete(agendamento);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    @Transactional(readOnly = true)
    public AgendamentoDTO buscarPorId(Long idAgendamento)
            throws DefaultExceptionHandler {
        try {

            AgendamentoEntity agendamento = agendamentoRepository.findById(idAgendamento)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.NOT_FOUND.value(),
                            "Operação Inválida! Agendamento não encontrado."
                    ));

            return converterParaDTO(agendamento);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler exception) {
                throw exception;
            }

            throw new DefaultExceptionHandler(e);
        }
    }

    private AgendamentoDTO converterParaDTO(AgendamentoEntity agendamento) {

        return AgendamentoDTO.builder()
                .idAgendamento(agendamento.getIdAgendamento())
                .idServico(agendamento.getServico().getIdServico())
                .idPlano(agendamento.getPlano().getIdPlano())
                .idModalidade(agendamento.getModalidade().getIdModalidade())
                .nomeCliente(agendamento.getNomeCliente())
                .email(agendamento.getEmail())
                .telefone(agendamento.getTelefone())
                .dataAgendamento(agendamento.getDataAgendamento())
                .horarioAgendamento(agendamento.getHorarioAgendamento())
                .observacoes(agendamento.getObservacoes())
                .statusAgendamentos(agendamento.getStatusAgendamento())
                .criadoEm(agendamento.getCriadoEm())
                .atualizadoEm(agendamento.getAtualizadoEm())
                .build();
    }
}