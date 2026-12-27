package br.com.escaleira.escaleira_api.dto;

import lombok.*;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServicoDTO {

    private Long idServico;
    private String nome;
    private String slug;
    private String descricao;
    private Boolean ativo;
    private Integer ordemExibicao;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}
