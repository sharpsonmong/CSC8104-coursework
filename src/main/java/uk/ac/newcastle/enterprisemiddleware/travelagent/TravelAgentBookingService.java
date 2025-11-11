package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;


/**
 * <p>This Service assumes the Control responsibility in the ECB pattern.</p>
 *
 * <p>The validation is done here so that it may be used by other Boundary Resources. Other Business Logic would go here
 * as well.</p>
 */
@Dependent
public class TravelAgentBookingService {
	@Inject
	@Named("logger")
	Logger log;
	
	@Inject
	TravelAgentBookingRepository crud;
	
    /**
     * <p>Returns a List of all persisted {@link TravelAgentBooking} objects.<p/>
     *
     * @return List of TravelAgentBooking objects
     */
    public List<TravelAgentBooking> findAll() {
        return crud.findAll();
    }
    
    /**
     * <p>Returns a single TravelAgentBooking object, specified by a Long id.<p/>
     *
     * @param id The id field of the TravelAgentBooking to be returned
     * @return The TravelAgentBooking with the specified id
     */
    public TravelAgentBooking findById(Long id) {
        return crud.findById(id);
    }
	
    /**
     * <p>Returns a List of all persisted {@link TravelAgentBooking} objects by customer id<p/>
     *
     * @return List of TravelAgentBooking objects
     */
    public List<TravelAgentBooking> findAllByCustomerId(Long id) {
        return crud.findAllByCustomerId(id);
    }
    
    /**
     * <p>Writes the provided TravelAgentBooking object to the application database.<p/>
     *
     * <p>Validates the data in the provided TravelAgentBooking object using a {@link TravelAgentBookingValidator} object.<p/>
     */
    public TravelAgentBooking create(TravelAgentBooking travelAgentBooking) throws Exception {
        log.info("TravelAgentBookingService.create() - Creating " + travelAgentBooking.toString());
        return crud.create(travelAgentBooking);
    }
    
    /**
     * <p>Deletes the provided TravelAgentBooking object from the application database if found there.<p/>
     *
     * @param travelAgentBooking The TravelAgentBooking object to be removed from the application database
     * @return The TravelAgentBooking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    public TravelAgentBooking delete(TravelAgentBooking travelAgentBooking) throws Exception {
        log.info("delete() - Deleting " + travelAgentBooking.toString());

        TravelAgentBooking deletedTravelAgentBooking = null;

        if (travelAgentBooking.getId() != null) {
            deletedTravelAgentBooking = crud.delete(travelAgentBooking);
        } else {
            log.info("delete() - No ID was found so can't Delete.");
        }

        return deletedTravelAgentBooking;
    }
}
