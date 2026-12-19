package br.com.xpto.handler;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerMvcTest {
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ValidationController())
          .setControllerAdvice(new GlobalExceptionHandler())
          .build();

  @Test
  void shouldReturnFieldErrorsForInvalidBody() throws Exception {
    mvc.perform(post("/check").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
        .andExpect(jsonPath("$.validations[0].field").value("name"))
        .andExpect(jsonPath("$.validations[0].message").value("Name is required."));
  }

  @Test
  void shouldReturnParameterErrorsForBlankName() throws Exception {
    mvc.perform(get("/check").param("name", " "))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.validations[0].field").value("name"))
        .andExpect(jsonPath("$.validations[0].message").value("Name is required."));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{", ""})
  void shouldRejectMalformedOrMissingBody(String body) throws Exception {
    mvc.perform(post("/check").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
        .andExpect(jsonPath("$.message").value("Invalid request body."))
        .andExpect(jsonPath("$.validations").doesNotExist());
  }

  record Input(@NotBlank(message = "Name is required.") String name) {}

  @RestController
  class ValidationController {
    @PostMapping("/check")
    void body(@Valid @RequestBody Input input) {}

    @GetMapping("/check")
    void query(@RequestParam @NotBlank(message = "Name is required.") String name) {}
  }
}
