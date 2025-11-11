package uk.ac.newcastle.enterprisemiddleware.hotel;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentService;

/**
 * <p>This Service assumes the Control responsibility in the ECB pattern.</p>
 *
 * <p>The validation is done here so that it may be used by other Boundary Resources. Other Business Logic would go here
 * as well.</p>
 */
@Dependent
public class HotelService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    HotelValidator validator;
    
    @Inject
    HotelRepository crud;
    
    @Inject
    TravelAgentService travelAgentService;
    
    /**
     * <p>Returns a single Hotel object, specified by a Long id.<p/>
     *
     * @param id The id field of the Hotel to be returned
     * @return The Hotel with the specified id
     */
    public Hotel findById(Long id) {
    	return crud.findById(id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link Hotel} objects, sorted alphabetically by name.<p/>
     *
     * @return List of Hotel objects
     */
    public List<Hotel> findAllOrderedByName() {
        return crud.findAllOrderedByName();
    }
    
    /**
     * <p>Writes the provided Hotel object to the application database.<p/>
     *
     * <p>Validates the data in the provided Hotel object using a {@link HotelValidator} object.<p/>
     */
    public Hotel create(Hotel hotel) throws Exception {
        log.info("HotelService.create() - Creating " + hotel.toString());

        // Check to make sure the data fits with the parameters in the Hotel model and passes validation.
        validator.validateHotel(hotel);

        return crud.create(hotel);
    }
    
    /**
     * <p>Deletes the provided Hotel object from the application database if found there.<p/>
     *
     * @param hotel The Hotel object to be removed from the application database
     * @return The Hotel object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    public Hotel delete(Hotel hotel) throws Exception {
        log.info("delete() - Deleting " + hotel.toString());

        Hotel deletedHotel = null;

        if (hotel.getId() != null) {
        	List<Booking> bookings = hotel.getBookings();
    		if (bookings != null) {
    			for (Booking booking: bookings) {
    				if (booking.getTravelAgentBooking() != null) {
    					travelAgentService.delete(booking.getTravelAgentBooking());        			
    				}
    			}
    		}
            deletedHotel = crud.delete(hotel);
        } else {
            log.info("delete() - No ID was found so can't Delete.");
        }

        return deletedHotel;
    }

}
