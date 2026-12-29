package br.com.xpto.stock.presentation;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class StockOpenApiConfiguration {

  @Bean
  OpenApiCustomizer stockQueryParameters() {
    return openApi -> {
      var stocks = openApi.getPaths().get("/v1/stocks");
      if (stocks != null && stocks.getGet() != null) {
        stocks.getGet().getParameters().stream()
            .filter(
                parameter ->
                    "query".equals(parameter.getIn()) && "sku".equals(parameter.getName()))
            .forEach(parameter -> parameter.setRequired(false));
      }
    };
  }
}
