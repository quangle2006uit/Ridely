package dev.Quang.Ridely.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNAUTHORIZED(1001, "Unauthorized", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND(1002, "User not found", HttpStatus.NOT_FOUND),
    FORBIDDEN(1003, "Access denied", HttpStatus.FORBIDDEN),
    INVALID_REQUEST(1004, "Invalid request", HttpStatus.BAD_REQUEST),
    DATA_CONFLICT(1005, "Data conflict", HttpStatus.CONFLICT),
    INVALID_CREDENTIALS(1006, "Username or password is incorrect", HttpStatus.UNAUTHORIZED),
    USERNAME_EXISTED(1007, "Username already exists", HttpStatus.CONFLICT),
    PHONE_NUMBER_EXISTED(1008, "Phone number already exists", HttpStatus.CONFLICT),
    EMAIL_EXISTED(1009, "Email already exists", HttpStatus.CONFLICT),
    INTERNAL_ERROR(9999, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);



    private final int code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(int code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}
