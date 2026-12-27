package br.com.escaleira.escaleira_api.dto;

import lombok.*;
import br.com.escaleira.escaleira_api.enums.TipoUsuario;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {

    private String accessToken;
    private String refreshToken;

    private Long idUsuario;
    private TipoUsuario tipoUsuario;
}
