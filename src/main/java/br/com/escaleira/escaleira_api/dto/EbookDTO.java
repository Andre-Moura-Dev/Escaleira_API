package br.com.escaleira.escaleira_api.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import br.com.escaleira.escaleira_api.enums.CategoriaEbook;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EbookDTO {

    private Long idEbook;
    private String titulo;
    private String slug;
    private String descricao;
    private CategoriaEbook categoriaEbook;
    private BigDecimal preco;
    private byte[] capaUrl;
    private byte[] arquivoUrl;
    private Boolean ativo;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}
