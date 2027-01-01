package dev.Quang.Ridely.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.Quang.Ridely.exception.ErrorCode;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(int code, String message, Map<String, String> errors) {

    public static ErrorResponse of(ErrorCode errorCode) {
        return new ErrorResponse(errorCode.getCode(), errorCode.getMessage(), null);
    }
}
