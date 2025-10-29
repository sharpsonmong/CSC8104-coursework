package uk.ac.newcastle.enterprisemiddleware.hotel;

import java.util.HashSet;
import java.util.Set;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;
import javax.validation.Validator;


/**
 * <p>This class provides methods to check Hotel objects against arbitrary requirements.</p>
 *
 */
@ApplicationScoped
public class HotelValidator {

	@Inject
    Validator validator;

    @Inject
    HotelRepository crud;
    
    /**
     * <p>Validates the given Hotel object and throws validation exceptions based on the type of error. If the error is standard
     * bean validation errors then it will throw a ConstraintValidationException with the set of the constraints violated.<p/>
     *
     * @param hotel The Hotel object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws ValidationException If contact with the same email already exists
     */
    void validateHotel(Hotel hotel) throws ConstraintViolationException, ValidationException {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Hotel>> violations = validator.validate(hotel);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }
        if (phoneNumberAlreadyExists(hotel.getPhoneNumber())) {
            throw new UniquePhoneNumberException("Unique Phone Number Violation");
        }
    }
    
    /**
     * <p>Checks if a hotel with the same phone number is already registered. This is the only way to easily capture the
     * "@UniqueConstraint(columnNames = "phone_number")" constraint from the Hotel class.</p>
     *
     *
     * @param phoneNumber The phoneNumber to check is unique
     * @return boolean which represents whether the phoneNumber was found
     */
    boolean phoneNumberAlreadyExists(String phoneNumber) {
        Hotel hotel = null;
        try {
        	hotel = crud.findByPhoneNumber(phoneNumber);
        } catch (NoResultException e) {
            // ignore
        }

        return hotel != null;
    }
}
