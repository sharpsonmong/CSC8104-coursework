package uk.ac.newcastle.enterprisemiddleware.booking;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;

import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.hotel.HotelService;
import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentBooking;
import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentBookingService;
import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentService;


/**
 * <p>This Service assumes the Control responsibility in the ECB pattern.</p>
 *
 * <p>The validation is done here so that it may be used by other Boundary Resources. Other Business Logic would go here
 * as well.</p>
 */
@Dependent
public class BookingService {
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    BookingValidator validator;
    
    @Inject
    BookingRepository crud;
    
	@Inject
	CustomerService customerService;
	
	@Inject
	HotelService hotelService;
	
    @Inject
    TravelAgentService travelAgentService;
    
    
    /**
     * <p>Returns a single Booking object, specified by a Long id.<p/>
     *
     * @param id The id field of the Booking to be returned
     * @return The Booking with the specified id
     */
    public Booking findById(Long id) {
        return crud.findById(id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link Booking} objects, sorted alphabetically by name.<p/>
     *
     * @return List of Booking objects
     */
    public List<Booking> findAllOrderedByDate() {
        return crud.findAllOrderedByDate();
    }
    
    /**
     * <p>Returns a List of all persisted {@link Booking} objects by customer id, sorted alphabetically by name.<p/>
     *
     * @return List of Booking objects
     */
    public List<Booking> findAllByCustomerId(Long id) {
        return crud.findAllByCustomerId(id);
    }
    
    /**
     * <p>Writes the provided Booking object to the application database.<p/>
     *
     * <p>Validates the data in the provided Booking object using a {@link BookingValidator} object.<p/>
     */
    public Booking create(Booking booking) throws Exception {
        log.info("BookingService.create() - Creating Hotel ID: " + booking.getHotelId() + "Date: "+ booking.getBookingDate());

		if (customerService.findById(booking.getCustomerId()) == null){
			throw new CustomerIdNotFoundException("Customer id does not exists");
		}
		
		if (hotelService.findById(booking.getHotelId()) == null){
            throw new HotelIdNotFoundException("Hotel id does not exists");
		}
        
        // Check to make sure the data fits with the parameters in the Booking model and passes validation.
        validator.validateBooking(booking);

        return crud.create(booking);
    }
    
    /**
     * <p>Deletes the provided Booking object from the application database if found there.<p/>
     *
     * @param booking The Booking object to be removed from the application database
     * @return The Booking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    public Booking delete(Booking booking) throws Exception {
        log.info("Booking delete() - Deleting " + booking.toString());

        Booking deletedBooking = null;

        if (booking.getId() != null) {
        	TravelAgentBooking travelAgentBooking = booking.getTravelAgentBooking();
        	if (travelAgentBooking != null) {
        		log.info(travelAgentBooking.toString());        		
        		travelAgentService.delete(travelAgentBooking);
        	}

            deletedBooking = crud.delete(booking);
        } else {
            log.info("delete() - No ID was found so can't Delete.");
        }

        return deletedBooking;
    }

}
