package br.com.escaleira.escaleira_api.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "TBL_PLANOS")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PLANO")
    private Long idPlano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "SERVICO_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_servicos_planos"))
    @JsonBackReference
    private ServicoEntity servico;

    @Column(name = "NOME", nullable = false, length = 120)
    private String nome;

    @Column(name = "DESCRICAO", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "DURACAO_MESES", nullable = false)
    private Integer duracaoMeses;

    @Column(name = "PRECO", nullable = false)
    private BigDecimal preco;

    @Builder.Default
    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;

    @Builder.Default
    @Column(name = "ORDEM_EXIBICAO", nullable = false)
    private Integer ordemExibicao = 0;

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
