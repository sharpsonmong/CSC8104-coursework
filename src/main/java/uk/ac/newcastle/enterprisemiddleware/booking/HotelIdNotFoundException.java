package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.validation.ValidationException;

/**
 * <p>ValidationException caused if a Hotel booking date conflicts with that of another Booking.</p>
 *
 * <p>This violates the uniqueness constraint.</p>
 */
public class HotelIdNotFoundException extends ValidationException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public HotelIdNotFoundException(String message) {
        super(message);
    }

    public HotelIdNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public HotelIdNotFoundException(Throwable cause) {
        super(cause);
    }
    
}
