package br.com.escaleira.escaleira_api.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlterarSenhaDTO {

    private String senhaAtual;
    private String novaSenha;
}
