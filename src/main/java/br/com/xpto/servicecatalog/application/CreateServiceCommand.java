package br.com.xpto.servicecatalog.application;

import java.math.BigDecimal;

public record CreateServiceCommand(String name, BigDecimal unitPrice) {}
