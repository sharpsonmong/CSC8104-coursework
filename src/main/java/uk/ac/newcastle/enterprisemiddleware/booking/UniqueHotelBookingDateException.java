package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.validation.ValidationException;

/**
 * <p>ValidationException caused if a Hotel booking date conflicts with that of another Booking.</p>
 *
 * <p>This violates the uniqueness constraint.</p>
 */
public class UniqueHotelBookingDateException extends ValidationException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public UniqueHotelBookingDateException(String message) {
        super(message);
    }

    public UniqueHotelBookingDateException(String message, Throwable cause) {
        super(message, cause);
    }

    public UniqueHotelBookingDateException(Throwable cause) {
        super(cause);
    }
    
}
