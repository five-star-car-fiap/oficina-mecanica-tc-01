package br.com.xpto.shared.presentation;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(T data, ApiError error) {

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(data, null);
  }

  public static <T> ApiResponse<T> error(String message, List<FieldError> fields) {
    return new ApiResponse<>(null, new ApiError(message, fields, LocalDateTime.now()));
  }

  public static <T> ApiResponse<T> error(String message) {
    return new ApiResponse<>(null, new ApiError(message, null, LocalDateTime.now()));
  }

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record ApiError(
      String message,
      List<FieldError> fields,
      @JsonFormat(
              shape = JsonFormat.Shape.STRING,
              pattern = "yyyy-MM-dd HH:mm:ss",
              timezone = "UTC")
          LocalDateTime timestamp) {}

  public record FieldError(String field, String message) {}
}
