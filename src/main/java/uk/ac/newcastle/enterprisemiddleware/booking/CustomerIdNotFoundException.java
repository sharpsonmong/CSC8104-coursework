package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.validation.ValidationException;

/**
 * <p>ValidationException caused if a Hotel booking date conflicts with that of another Booking.</p>
 *
 * <p>This violates the uniqueness constraint.</p>
 */
public class CustomerIdNotFoundException extends ValidationException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public CustomerIdNotFoundException(String message) {
        super(message);
    }

    public CustomerIdNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public CustomerIdNotFoundException(Throwable cause) {
        super(cause);
    }
    
}
