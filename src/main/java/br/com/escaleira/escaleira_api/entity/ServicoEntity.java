package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "TBL_SERVICOS")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SERVICO")
    private Long idServico;

    @Column(name = "NOME", nullable = false, length = 120)
    private String nome;

    @Column(name = "SLUG", nullable = false, unique = true, length = 140)
    private String slug;

    @Column(name = "DESCRICAO", nullable = false, columnDefinition = "TEXT")
    private String descricao;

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

    @Builder.Default
    @OneToMany(mappedBy = "servico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlanoEntity> planos = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "servico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AgendamentoEntity> agendamentos = new ArrayList<>();

    @Builder.Default
    @OneToMany(
            mappedBy = "servico",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ServicoModalidadeEntity> servicosModalidades = new ArrayList<>();
}
