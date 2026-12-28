package br.com.xpto.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Set;
import org.springframework.data.domain.Pageable;

public class PageableValidator implements ConstraintValidator<ValidPageable, Pageable> {

  private int maxSize;
  private Set<String> allowedSortFields;

  @Override
  public void initialize(ValidPageable annotation) {
    this.maxSize = annotation.maxSize();
    this.allowedSortFields = Set.of(annotation.allowedSortFields());
  }

  @Override
  public boolean isValid(Pageable pageable, ConstraintValidatorContext context) {
    if (pageable == null) {
      return true;
    }
    boolean validSize = pageable.getPageSize() <= maxSize;
    boolean validSort =
        pageable.getSort().stream()
            .allMatch(order -> allowedSortFields.contains(order.getProperty()));

    return validSize && validSort;
  }
}
