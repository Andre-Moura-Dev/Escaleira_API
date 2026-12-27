package br.com.escaleira.escaleira_api.dto;

import br.com.escaleira.escaleira_api.enums.TipoUsuario;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {

    private Long idUsuario;
    private String nome;
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    private TipoUsuario tipoUsuario;
    private Boolean ativo = true;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}
