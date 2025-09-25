package flightbooking.shared.validation;

import flightbooking.flight.dto.FlightDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DifferentCitiesValidator implements ConstraintValidator<DifferentCities, FlightDTO> {
    @Override
    public boolean isValid(FlightDTO flightDTO, ConstraintValidatorContext constraintValidatorContext) {
        if (flightDTO.getDepartureCity() == null || flightDTO.getDestinationCity() == null) {
            return true;
        }

        return !flightDTO.getDepartureCity().equalsIgnoreCase(flightDTO.getDestinationCity());
    }
}
