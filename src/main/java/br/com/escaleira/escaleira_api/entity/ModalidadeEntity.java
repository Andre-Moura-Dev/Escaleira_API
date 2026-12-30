package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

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

    @Builder.Default
    @OneToMany(mappedBy = "modalidade", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AgendamentoEntity> agendamentos = new ArrayList<>();

    @Builder.Default
    @OneToMany(
            mappedBy = "modalidade",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ServicoModalidadeEntity> servicosModalidades = new ArrayList<>();

    @Builder.Default
    @OneToMany(
            mappedBy = "modalidade",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PlanoModalidadeEntity> planosModalidades = new ArrayList<>();
}
