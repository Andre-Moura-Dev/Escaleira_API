package br.com.escaleira.escaleira_api.exceptions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorResponse {

    private Integer statusCode;
    private String userMessage;
    private String developerMessage;
}
