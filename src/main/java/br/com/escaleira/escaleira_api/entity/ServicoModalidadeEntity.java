package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "TBL_SERVICOS_MODALIDADES",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_servico_modalidade",
                        columnNames = {"SERVICO_ID", "MODALIDADE_ID"}
                )
        }
)
public class ServicoModalidadeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SERVICO_MODALIDADE")
    private Long idServicoModalidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "SERVICO_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_servicos_modalidades_servico")
    )
    private ServicoEntity servico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "MODALIDADE_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_servicos_modalidades_modalidade")
    )
    private ModalidadeEntity modalidade;

    @Builder.Default
    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;
}