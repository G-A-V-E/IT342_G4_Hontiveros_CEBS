package edu.cit.hontiveros.cebs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDTO<T> {
    private boolean success;
    private String message;
    private T data;
    private Object error;

    public static <T> ResponseDTO<T> ok(T data) {
        return new ResponseDTO<>(true, "Success", data, null);
    }

    public static <T> ResponseDTO<T> ok(String message, T data) {
        return new ResponseDTO<>(true, message, data, null);
    }

    public static <T> ResponseDTO<T> error(String message) {
        return new ResponseDTO<>(false, message, null, message);
    }

    public static <T> ResponseDTO<T> error(String message, Object error) {
        return new ResponseDTO<>(false, message, null, error);
    }
}