package br.com.escaleira.escaleira_api.dto;

import lombok.*;
import br.com.escaleira.escaleira_api.enums.EstadoConteudo;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConteudoDTO {

    private Long idConteudo;
    private String titulo;
    private String slug;
    private String resumo;
    private String conteudo;
    private byte[] imagemUrl;
    private EstadoConteudo conteudos;
    private OffsetDateTime dataPublicacao;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;
}