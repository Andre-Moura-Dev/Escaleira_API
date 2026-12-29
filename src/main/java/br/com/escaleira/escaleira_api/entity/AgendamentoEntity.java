package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;
import br.com.escaleira.escaleira_api.enums.StatusAgendamento;

import java.util.Date;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TBL_AGENDAMENTOS")
@Builder
public class AgendamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AGENDAMENTO")
    private Long idAgendamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "SERVICO_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_agendamentos_servicos"))
    private ServicoEntity servico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "PLANO_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_agendamentos_planos"))
    private PlanoEntity plano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "MODALIDADE_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_agendamentos_modalidades"))
    private ModalidadeEntity modalidade;

    @Column(name = "NOME_CLIENTE", nullable = false, length = 150)
    private String nomeCliente;

    @Column(name = "EMAIL", nullable = false, length = 180, unique = true)
    private String email;

    @Column(name = "TELEFONE", nullable = false, length = 30)
    private String telefone;

    @Column(name = "DATA_AGENDAMENTO", nullable = false)
    private Date dataAgendamento;

    @Column(name = "HORARIO_AGENDAMENTO", nullable = false)
    private Date horarioAgendamento;

    @Column(name = "OBSERVACOES", nullable = false, columnDefinition = "TEXT")
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 100)
    @Builder.Default
    private StatusAgendamento statusAgendamento = StatusAgendamento.PENDENTE;

    @Column(name = "CRIADO_EM", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "ATUALIZADO_EM", nullable = false)
    private OffsetDateTime atualizadoEm;

    @PrePersist
    protected void prePersist() {
        OffsetDateTime agora = OffsetDateTime.now();

        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    protected void preUpdate() {
        this.atualizadoEm = OffsetDateTime.now();
    }
}
