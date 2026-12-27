package br.com.escaleira.escaleira_api.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanoDTO {

    private Long idPlano;
    private Long idServico;
    private String nome;
    private String descricao;
    private Integer duracaoMeses;
    private BigDecimal preco;
    private Boolean ativo;
    private Integer ordemExibicao;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}
