package uk.ac.newcastle.enterprisemiddleware.booking;

import java.util.Date;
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
 * <p>This class provides methods to check Booking objects against arbitrary requirements.</p>
 *
 */
@ApplicationScoped
public class BookingValidator {

	@Inject
    Validator validator;

    @Inject
    BookingRepository crud;
    
    /**
     * <p>Validates the given Booking object and throws validation exceptions based on the type of error. If the error is standard
     * bean validation errors then it will throw a ConstraintValidationException with the set of the constraints violated.<p/>
     *
     * @param booking The Booking object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws ValidationException If contact with the same email already exists
     */
    void validateBooking(Booking booking) throws ConstraintViolationException, ValidationException {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Booking>> violations = validator.validate(booking);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }
        if (BookingAlreadyExists(booking.getHotelId(), booking.getBookingDate())) {
        	throw new UniqueHotelBookingDateException("Unique Hotel and Booking Date Violation");
        }
    }
    
    /**
     * <p>Checks if a booking with the same booking id and date is already registered. This is the only way to easily capture the
     * "@UniqueConstraint(columnNames = {"booking_id", "booking_date"})" constraint from the Booking class.</p>
     *
     *
     * @param hotelId The hotel id to check is unique
     * @param bookingDate The booking date to check is unique
     * @return boolean which represents whether the phoneNumber was found
     */
    boolean BookingAlreadyExists(Long hotelId, Date bookingDate) {
        Booking booking = null;
        try {
        	booking = crud.findByHotelIdAndBookingDate(hotelId, bookingDate);
        } catch (NoResultException e) {
            // ignore
        }

        return booking != null;
    }
    
    
}
