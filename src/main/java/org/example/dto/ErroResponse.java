package org.example.dto;

import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.util.List;

public record ErroResponse(String timestamp, int status, String erro, String mensagem,
                           String caminho, List<String> detalhes) {

    public static ErroResponse de(HttpStatus status, String mensagem, String caminho, List<String> detalhes) {
        return new ErroResponse(OffsetDateTime.now().toString(), status.value(),
                status.getReasonPhrase(), mensagem, caminho, detalhes);
    }
}
