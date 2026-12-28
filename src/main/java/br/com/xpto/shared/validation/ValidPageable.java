package br.com.xpto.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PageableValidator.class)
@Documented
public @interface ValidPageable {

  String message() default "Invalid pagination parameters";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  int maxSize() default 50;

  String[] allowedSortFields() default {};
}
