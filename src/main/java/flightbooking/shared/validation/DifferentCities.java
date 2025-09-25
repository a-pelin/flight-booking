package flightbooking.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DifferentCitiesValidator.class)
@Documented
public @interface DifferentCities {

    String message() default "Departure and destination cities must be different.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

