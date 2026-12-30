package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "TBL_PLANOS_MODALIDADES",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_plano_modalidade",
                        columnNames = {"PLANO_ID", "MODALIDADE_ID"}
                )
        }
)
public class PlanoModalidadeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PLANO_MODALIDADE")
    private Long idPlanoModalidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "PLANO_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_planos_modalidades_plano")
    )
    private PlanoEntity plano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "MODALIDADE_ID",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_planos_modalidades_modalidade")
    )
    private ModalidadeEntity modalidade;

    @Column(name = "PRECO", precision = 10, scale = 2)
    private BigDecimal preco;

    @Builder.Default
    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;
}