package uk.ac.newcastle.enterprisemiddleware.customer;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;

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
public class CustomerService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    CustomerValidator validator;
    
    @Inject
    CustomerRepository crud;
    
    @Inject
    TravelAgentService travelAgentService;

    
    /**
     * <p>Returns a single Customer object, specified by a Long id.<p/>
     *
     * @param id The id field of the Customer to be returned
     * @return The Customer with the specified id
     */
    public Customer findById(Long id) {
    	return crud.findById(id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link Customer} objects, sorted alphabetically by name.<p/>
     *
     * @return List of Customer objects
     */
    public List<Customer> findAllOrderedByName() {
        return crud.findAllOrderedByName();
    }
    
    /**
     * <p>Returns a single Customer object, specified by a String email.</p>
     *
     * <p>If there is more than one Customer with the specified email, only the first encountered will be returned.<p/>
     *
     * @param email The email field of the Customer to be returned
     * @return The first Customer with the specified email
     */
    public Customer findByEmail(String email) {
        return crud.findByEmail(email);
    }
	
    /**
     * <p>Writes the provided Customer object to the application database.<p/>
     *
     * <p>Validates the data in the provided Customer object using a {@link CustomerValidator} object.<p/>
     */
    public Customer create(Customer customer) throws Exception {
        log.info("CustomerService.create() - Creating " + customer.toString());

        // Check to make sure the data fits with the parameters in the Customer model and passes validation.
        validator.validateCustomer(customer);

        return crud.create(customer);
    }
    
    /**
     * <p>Deletes the provided Customer object from the application database if found there.<p/>
     *
     * @param customer The Customer object to be removed from the application database
     * @return The Customer object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    public Customer delete(Customer customer) throws Exception {
        log.info("delete() - Deleting " + customer.toString());

        Customer deletedCustomer = null;

        if (customer.getId() != null) {
        	List<TravelAgentBooking> travelAgentBookings = customer.getTravelAgentBooking();
        	if (travelAgentBookings != null) {
        		for(TravelAgentBooking booking: travelAgentBookings) {
        			log.info(booking.toString());	
        			travelAgentService.delete(booking);
        		}
        	}
        	deletedCustomer = crud.delete(customer);
        } else {
            log.info("delete() - No ID was found so can't Delete.");
        }

        return deletedCustomer;
    }

}
