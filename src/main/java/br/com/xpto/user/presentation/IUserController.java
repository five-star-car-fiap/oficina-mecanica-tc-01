package br.com.xpto.user.presentation;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.shared.validation.ValidPageable;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Users")
public interface IUserController {

  record UserResult(UserResponse data) {}

  record UserPageResult(Page<UserResponse> data) {}

  record UserErrorResponse(ApiResponse.ApiError error) {}

  @Operation(summary = "Find a user by ID")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "User found",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResult.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "The ID must be a positive integer",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "No user matches the ID",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class)))
  })
  ResponseEntity<ApiResponse<UserResponse>> getUserById(
      @Positive(message = "User ID must be positive.") Long id);

  @Hidden
  ResponseEntity<ApiResponse<UserResponse>> getUserByCpf(
      @NotBlank(message = "CPF is required.") @CPF(message = "Invalid CPF.") String cpf);

  @Hidden
  ResponseEntity<ApiResponse<UserResponse>> getUserByCnpj(
      @NotBlank(message = "CNPJ is required.") @CNPJ(message = "Invalid CNPJ.") String cnpj);

  @Operation(
      summary = "List users or find a user by CPF or CNPJ",
      description =
          "Supply either cpf or cnpj to retrieve one user. Omit both to retrieve a page of users. "
              + "For lists, request up to 100 users per page and sort by name or id.",
      parameters = {
        @Parameter(
            name = "cpf",
            in = ParameterIn.QUERY,
            description = "Individual CPF",
            schema = @Schema(type = "string")),
        @Parameter(
            name = "cnpj",
            in = ParameterIn.QUERY,
            description = "Company CNPJ",
            schema = @Schema(type = "string"))
      })
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "A page of users (possibly empty), or one user matching the document",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(oneOf = {UserPageResult.class, UserResult.class}))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid CPF, CNPJ, page size or sort field, or both documents supplied",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "No user matches the supplied CPF or CNPJ",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class)))
  })
  ResponseEntity<ApiResponse<Page<UserResponse>>> listAll(
      @ParameterObject
          @ValidPageable(
              maxSize = 100,
              allowedSortFields = {"name", "id"})
          Pageable pageable);

  @Operation(summary = "Create a user", description = "Provide exactly one document, CPF or CNPJ.")
  @RequestBody(
      required = true,
      content =
          @Content(
              mediaType = APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = CreateUserRequest.class),
              examples = {
                @ExampleObject(name = "Individual (CPF)", value = INDIVIDUAL_EXAMPLE),
                @ExampleObject(name = "Company (CNPJ)", value = COMPANY_EXAMPLE)
              }))
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201",
        description = "User created",
        headers =
            @Header(
                name = "Location",
                description = "Path to the created user",
                schema = @Schema(type = "string", example = "/v1/users/42")),
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResult.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid user data or unreadable request body",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "409",
        description = "CPF, CNPJ, email or phone number already in use",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "500",
        description = "Unexpected database integrity error",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class)))
  })
  ResponseEntity<ApiResponse<UserResponse>> create(@Valid CreateUserRequest request);

  @Operation(
      summary = "Update a user",
      description = "The document number may change, but the person type must remain the same.")
  @RequestBody(
      required = true,
      content =
          @Content(
              mediaType = APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = CreateUserRequest.class),
              examples = {
                @ExampleObject(name = "Individual (CPF)", value = INDIVIDUAL_UPDATE_EXAMPLE),
                @ExampleObject(name = "Company (CNPJ)", value = COMPANY_UPDATE_EXAMPLE)
              }))
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "User updated",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResult.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid ID, invalid user data or unreadable request body",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "No user matches the ID",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "409",
        description = "CPF, CNPJ, email or phone number already in use by another user",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "422",
        description = "Cannot switch between an individual and a company",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "500",
        description = "Unexpected database integrity error",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class)))
  })
  ResponseEntity<ApiResponse<UserResponse>> update(
      @Positive(message = "User ID must be positive.") Long id, @Valid CreateUserRequest request);

  @Operation(summary = "Delete a user")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "204",
        description = "User deleted",
        content = @Content),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "The ID must be a positive integer",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "No user matches the ID",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "500",
        description = "Unexpected database integrity error",
        content =
            @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserErrorResponse.class)))
  })
  ResponseEntity<Void> delete(@Positive(message = "User ID must be positive.") Long id);

  String INDIVIDUAL_EXAMPLE =
      """
      {
        "name": "Peter Parker",
        "cpf": "37482915664",
        "contact": {
          "phone": "11987654321",
          "email": "peter.parker@example.com"
        },
        "address": {
          "street": "Rua do Homem-Aranha",
          "number": "616",
          "complement": "Apto 42",
          "zipCode": "01310200",
          "neighborhood": "Bela Vista",
          "city": "São Paulo",
          "state": "SP"
        }
      }
      """;

  String COMPANY_EXAMPLE =
      """
      {
        "name": "S.H.I.E.L.D. Brasil",
        "cnpj": "48372916000107",
        "contact": {
          "phone": "4132456789",
          "email": "contato.shield.brasil@example.com"
        },
        "address": {
          "street": "Avenida dos Vingadores",
          "number": "3000",
          "complement": "Base da S.H.I.E.L.D., setor 7",
          "zipCode": "80230010",
          "neighborhood": "Rebouças",
          "city": "Curitiba",
          "state": "PR"
        }
      }
      """;

  String INDIVIDUAL_UPDATE_EXAMPLE =
      """
      {
        "name": "Peter Benjamin Parker",
        "cpf": "37482915664",
        "contact": {
          "phone": "11987651616",
          "email": "peter.parker.fotografia@example.com"
        },
        "address": {
          "street": "Rua do Clarim Diário",
          "number": "616",
          "complement": "Redação, sala 12",
          "zipCode": "01001000",
          "neighborhood": "Sé",
          "city": "São Paulo",
          "state": "SP"
        }
      }
      """;

  String COMPANY_UPDATE_EXAMPLE =
      """
      {
        "name": "S.H.I.E.L.D. Brasil",
        "cnpj": "48372916000107",
        "contact": {
          "phone": "6132450707",
          "email": "operacoes.shield@example.com"
        },
        "address": {
          "street": "Avenida Nick Fury",
          "number": "707",
          "complement": "Centro de Operações, nível 7",
          "zipCode": "70040900",
          "neighborhood": "Asa Norte",
          "city": "Brasília",
          "state": "DF"
        }
      }
      """;
}
