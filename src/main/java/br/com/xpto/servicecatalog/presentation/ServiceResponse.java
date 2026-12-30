package br.com.xpto.servicecatalog.presentation;

import java.math.BigDecimal;

public record ServiceResponse(Long id, String name, BigDecimal unitPrice) {}
