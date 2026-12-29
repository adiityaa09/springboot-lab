package edu.sst.volunteershifthub.validation;

import jakarta.validation.*;
import java.lang.annotation.*;

@Target({
  ElementType.FIELD,
  ElementType.PARAMETER,
  ElementType.TYPE_USE,
  ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TrimmedTextValidator.class)
public @interface TrimmedText {
  String message() default "must be nonblank and have {min} to {max} characters after trimming";

  int min() default 1;

  int max() default 40;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
