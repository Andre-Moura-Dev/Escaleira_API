package br.com.escaleira.escaleira_api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import br.com.escaleira.escaleira_api.enums.CategoriaEbook;

@Data
@Entity
@Table(name = "TBL_EBOOKS")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EbookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_EBOOK")
    private Long idEbook;

    @Column(name = "TITULO", nullable = false, length = 180)
    private String titulo;

    @Column(name = "SLUG", nullable = false, length = 200, unique = true)
    private String slug;

    @Column(name = "DESCRICAO", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORIA", nullable = false, length = 50)
    @Builder.Default
    private CategoriaEbook categoriaEbook = CategoriaEbook.NUTRICAO;

    @Column(name = "PRECO", nullable = false)
    private BigDecimal preco;

    @Column(name = "CAPA_URL", nullable = false, length = 255)
    private byte[] capaUrl;

    @Column(name = "ARQUIVO_URL", nullable = false, length = 255)
    private byte[] arquivoUrl;

    @Builder.Default
    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;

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
