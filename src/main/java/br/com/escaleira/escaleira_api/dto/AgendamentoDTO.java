package br.com.escaleira.escaleira_api.dto;

import br.com.escaleira.escaleira_api.enums.StatusAgendamento;
import lombok.*;
import java.util.Date;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendamentoDTO {

    private Long idAgendamento;

    // Chaves estrangeiras
    private Long idServico;
    private Long idPlano;
    private Long idModalidade;
    private String nomeCliente;
    private String email;
    private String telefone;
    private Date dataAgendamento;
    private Date horarioAgendamento;
    private String observacoes;
    private StatusAgendamento statusAgendamentos;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}
