package br.com.xpto.serviceorder.presentation;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record ServiceOrderResponse(
    Long id,
    Long customerId,
    Long vehicleId,
    String status,
    String reportedProblem,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt) {}
