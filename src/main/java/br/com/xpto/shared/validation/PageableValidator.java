package br.com.xpto.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;
import org.springframework.data.domain.Pageable;

public class PageableValidator implements ConstraintValidator<ValidPageable, Pageable> {

  private int maxSize;
  private Set<String> allowedSortFields;

  @Override
  public void initialize(ValidPageable annotation) {
    this.maxSize = annotation.maxSize();
    this.allowedSortFields = new LinkedHashSet<>(List.of(annotation.allowedSortFields()));
  }

  @Override
  public boolean isValid(Pageable pageable, ConstraintValidatorContext context) {
    if (pageable == null) {
      return true;
    }

    context.disableDefaultConstraintViolation();
    boolean valid = true;
    if (pageable.getPageSize() > maxSize) {
      context.buildConstraintViolationWithTemplate("Page size must not exceed {maxSize} items.")
          .addPropertyNode("size")
          .addConstraintViolation();
      valid = false;
    }

    for (var order : pageable.getSort()) {
      if (!allowedSortFields.contains(order.getProperty())) {
        String message = allowedSortFields.isEmpty()
            ? "Sorting is not allowed."
            : "Invalid sort field '{field}'. Allowed fields are: {allowed}.";
        context.unwrap(HibernateConstraintValidatorContext.class)
            .addMessageParameter("allowed", String.join(", ", allowedSortFields))
            .addMessageParameter("field", order.getProperty())
            .buildConstraintViolationWithTemplate(message)
            .addPropertyNode("sort")
            .addConstraintViolation();
        valid = false;
      }
    }
    return valid;
  }
}
