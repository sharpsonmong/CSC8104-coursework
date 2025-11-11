package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ClientWebApplicationException;

import uk.ac.newcastle.enterprisemiddleware.flight.FlightAgent;
import uk.ac.newcastle.enterprisemiddleware.flight.FlightAgentService;
import uk.ac.newcastle.enterprisemiddleware.flight.FlightBooking;
import uk.ac.newcastle.enterprisemiddleware.flight.FlightBookingService;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiAgent;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiAgentService;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiBooking;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiBookingService;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

/**
 * <p>This Service is to consolidate FlightBooking and Taxi Booking implementation
 */
@Dependent
public class TravelAgentService {
	@Inject
	@Named("logger")
	Logger log;
	
    @RestClient
    FlightBookingService flightBookingService;
	
    @RestClient
    TaxiBookingService taxiBookingService;
    
    @RestClient
    FlightAgentService flightAgentService;
    
    @RestClient
    TaxiAgentService taxiAgentService;
	
    private FlightAgent flightAgent;
    private TaxiAgent taxiAgent;
    
    /** 
     * Private method to create a unique Agent in Flight Booking Services
     */
    private void createFlightAgent() {
    	flightAgent = new FlightAgent();
    	flightAgent.setFirstName("YourFriendly");
    	flightAgent.setLastName("Colleague");
    	flightAgent.setEmail("YourFriendlyColleague@mail.com");
    	flightAgent.setPhoneNumber("01113335557");
    	
    	List<FlightAgent> agents = flightAgentService.getFlightAgent();
    	for (FlightAgent agent : agents) {
    	    if (flightAgent.equals(agent)) {
    	    	flightAgent = agent;
    	    	break;
    	    }
    	}
    	
    	if (flightAgent.getId() == null) {
    		try {
    			flightAgent = flightAgentService.createFlightAgent(flightAgent);    			
    		} catch (ClientWebApplicationException e) {
                throw new RestServiceException(e.getResponse().readEntity(String.class), e.getResponse().getStatusInfo().toEnum());
    		} catch (Exception e) {
    			throw e;
    		}
    	}
    }
    
    
    /** 
     * Private method to create a unique Agent in Taxi Booking Services
     */
    private void createTaxiAgent() {
    	taxiAgent = new TaxiAgent();
    	taxiAgent.setFirstName("YourFriendly");
    	taxiAgent.setLastName("Colleague");
    	taxiAgent.setEmail("YourFriendlyColleague@mail.com");
    	taxiAgent.setPhoneNumber("01113335557");
    	
    	List<TaxiAgent> agents = taxiAgentService.getTaxiAgent();
    	for (TaxiAgent agent : agents) {
    	    if (taxiAgent.equals(agent)) {
    	    	taxiAgent = agent;
    	    	break;
    	    }
    	}
    	
    	if (taxiAgent.getId() == null) {
    		try {
    			taxiAgent = taxiAgentService.createTaxiAgent(taxiAgent);    			
    		} catch (ClientWebApplicationException e) {
                throw new RestServiceException(e.getResponse().readEntity(String.class), e.getResponse().getStatusInfo().toEnum());
    		} catch (Exception e) {
    			throw e;
    		}
    	}
    }
    
    /**
     * Create FlightBooking and TaxiBooking with agent id. 
     * Roll back any bookings if failed
     * @throws exception if creation failed
     * @param travelAgent The TravelAgent which hold the id and date of bookings
     * @return TravelAgentBooking with partial completed info
     */
    public TravelAgentBooking create(TravelAgent travelAgent) {
    	
//    	if (flightAgent == null) {
//    	}
//    	if (taxiAgent == null) {
//    	}
    		createFlightAgent();
    		createTaxiAgent();
    	
        log.info("TravelAgentService.create() - Creating " + travelAgent.toString());

		FlightBooking flightBooking = new FlightBooking();
//		flightBooking.setId(null);
		flightBooking.setCustomerId(flightAgent.getId());
		flightBooking.setFlightId(travelAgent.getFlightId());
		flightBooking.setBookingDate(travelAgent.getFlightDate());

		log.info(flightBooking.toString());

		
		TaxiBooking taxiBooking = new TaxiBooking();
//		taxiBooking.setId(null);
		taxiBooking.setCustomerId(taxiAgent.getId());
		taxiBooking.setTaxiId(travelAgent.getTaxiId());
		taxiBooking.setBookingDate(travelAgent.getTaxiDate());	
		
		log.info(taxiBooking.toString());
			
		TravelAgentBooking travelAgentBooking = new TravelAgentBooking();

		try {
			flightBooking = flightBookingService.createBooking(flightBooking);
			taxiBooking = taxiBookingService.createBooking(taxiBooking);
			
			travelAgentBooking.setCustomerId(travelAgent.getCustomerId());
			travelAgentBooking.setFlightId(flightBooking.getId());
			travelAgentBooking.setTaxiId(taxiBooking.getId());
			
        } catch (Exception e) {
            // Handle generic exceptions
        	log.info("TravelAgentService");;
        	e.printStackTrace();
        	log.info(e.getClass().getName());
        	throw e;
        } finally {
        	if (
        			flightBooking.getId() == null || 
        			taxiBooking.getId() == null) {
        		log.info("Something went wrong!");
        		if (flightBooking.getId() != null ) {
    				try {
    					log.info(flightBooking.toString());
        				flightBookingService.deleteBooking(flightBooking.getId());        			
        			} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
        		}
        		if (taxiBooking.getId() != null ) {
        			try {
        				log.info(taxiBooking.toString());
						taxiBookingService.deleteBooking(taxiBooking.getId());
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
        		}
        	}
        }
		return travelAgentBooking;
    }
    
    /**
     * Delete bookings. Log any exception in console.
     * @param travelAgentBooking TravelAgentBooking which holds the bookings id
     * @return travelAgentBooking TravelAgentBooking the objects that is deleted
     */
    public TravelAgentBooking delete(TravelAgentBooking travelAgentBooking) {
        log.info("TravelAgentBooking delete() - Deleting " + travelAgentBooking.toString());
        
        try {            
			flightBookingService.deleteBooking(travelAgentBooking.getFlightId());
        } catch(Exception e){
        	log.info("flightBookingService");
        	log.log(Level.SEVERE, e.toString());
		}
        
        try {            
			taxiBookingService.deleteBooking(travelAgentBooking.getTaxiId());
        } catch(Exception e){
        	log.info("taxiBookingService");
        	log.log(Level.SEVERE, e.toString());
		}
        
        return travelAgentBooking;
    }
}
