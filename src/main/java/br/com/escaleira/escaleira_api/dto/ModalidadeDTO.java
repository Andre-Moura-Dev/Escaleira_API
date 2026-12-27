package br.com.escaleira.escaleira_api.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModalidadeDTO {

    private Long idModalidade;
    private String nome;
    private String descricao;
    private Boolean ativo;
}
