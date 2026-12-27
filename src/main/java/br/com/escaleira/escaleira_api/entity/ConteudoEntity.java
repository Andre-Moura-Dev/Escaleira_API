package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;
import br.com.escaleira.escaleira_api.enums.EstadoConteudo;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TBL_CONTEUDOS")
@Builder
public class ConteudoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CONTEUDO")
    private Long idConteudo;

    @Column(name = "TITULO", nullable = false, length = 180)
    private String titulo;

    @Column(name = "SLUG", nullable = false, length = 200)
    private String slug;

    @Column(name = "RESUMO", nullable = false, columnDefinition = "TEXT")
    private String resumo;

    @Column(name = "CONTEUDO", nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @Column(name = "IMAGEM_URL", nullable = false, length = 255)
    private byte[] imagemUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "PUBLICADO", nullable = false, length = 100)
    @Builder.Default
    private EstadoConteudo estadoConteudos = EstadoConteudo.OCULTO;

    @Column(name = "DATA_PUBLICACAO", nullable = false)
    private OffsetDateTime dataPublicacao;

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
