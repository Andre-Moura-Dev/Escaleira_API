package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "TBL_MODALIDADES")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModalidadeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MODALIDADE")
    private Long idModalidade;

    @Column(name = "NOME", nullable = false, length = 80)
    private String nome;

    @Column(name = "DESCRICAO", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Builder.Default
    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;
}
