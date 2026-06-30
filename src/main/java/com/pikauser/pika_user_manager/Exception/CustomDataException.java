package com.pikauser.pika_user_manager.Exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public class CustomDataException extends RuntimeException {

    private final transient Map<String, Object> data;

    private final HttpStatus httpStatus;

    /**
     * Create a new CustomDataException.
     *
     * @param message     A description of the exception.
     * @param data        Additional data associated with the exception.
     * @param httpStatus  The HTTP status code to be returned.
     */
    public CustomDataException(final String message, final Map<String, Object> data, final HttpStatus httpStatus) {
        super(message);
        this.data = data;
        this.httpStatus = httpStatus;
    }

}
