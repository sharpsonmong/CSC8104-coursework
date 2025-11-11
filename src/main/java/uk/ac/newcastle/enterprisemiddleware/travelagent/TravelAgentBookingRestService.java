package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.Transactional;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.jboss.resteasy.reactive.ClientWebApplicationException;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingService;
import uk.ac.newcastle.enterprisemiddleware.booking.CustomerIdNotFoundException;
import uk.ac.newcastle.enterprisemiddleware.booking.HotelIdNotFoundException;
import uk.ac.newcastle.enterprisemiddleware.booking.UniqueHotelBookingDateException;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

@Path("/travelagent")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TravelAgentBookingRestService {

    @Inject
    @Named("logger")
    Logger log;
    
    @Inject
    TravelAgentBookingService travelAgentBookingService;
    
    @Inject
    TravelAgentService travelAgentService;
    
	@Inject
	BookingService bookingService;

    
    /**
     * <p>Return all the TravelAgentBookings. They are sorted alphabetically by name.</p>
     * @return A Response containing a list of TravelAgentBookings
     */
    @GET
    @Operation(
            summary = "Fetch all TravelAgentBooking",
            description = "Returns a JSON array of all TravelAgentBooking object"
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description ="TravelAgentBooking found"),
    })
    public Response retrieveTravelAgentBookingsByCustomerId() {
        List<TravelAgentBooking> travelAgentBookings;
        travelAgentBookings = travelAgentBookingService.findAll();
        
        return Response.ok(travelAgentBookings).build();
    }
    
    /**
     * <p>Return all the TravelAgentBookings. They are sorted alphabetically by name.</p>
     * @return A Response containing a list of TravelAgentBookings
     */
    @GET
    @Path("/customer-id/{customerId:[0-9]+}")
    @Operation(
            summary = "Fetch all TravelAgentBooking by Customer id",
            description = "Returns a JSON array of all TravelAgentBooking object with the provided customer id."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description ="TravelAgentBooking found"),
            @APIResponse(responseCode = "404", description = "TravelAgentBooking with customer id not found")
    })
    public Response retrieveTravelAgentBookingsByCustomerId(@Parameter(description = "Customer id of TravelAgentBooking to be fetched", required = true)
    @Schema(minimum = "0")
    @PathParam("customerId")
    Long cust_id) {
        List<TravelAgentBooking> travelAgentBookings;
        travelAgentBookings = travelAgentBookingService.findAllByCustomerId(cust_id);
        if(travelAgentBookings.isEmpty()) {
        	
            // Verify that the travelAgentBooking exists. Return 404, if not present.
            throw new RestServiceException("No TravelAgentBooking with the customer id " + cust_id + " was found!", Response.Status.NOT_FOUND);
        }
        
//        List<TravelAgent> TravelAgents;
//        for(TravelAgentBooking tab: travelAgentBookings) {
//        	TravelAgent ta = new TravelAgent();
//        	ta.setBooking(bookingService.findById(tab.getHotelId()));
//        }
        return Response.ok(travelAgentBookings).build();
    }

    /**
     * <p>Creates a new booking from the values provided. Performs validation and will return a JAX-RS response with
     * either 201 (Resource created) or with a map of fields, and related errors.</p>
     *
     * @param booking The Booking object, constructed automatically from JSON input, to be <i>created</i> via
     * {@link TravelAgentBookingService#create(TravelAgentBooking)}
     * @return A Response indicating the outcome of the create operation
     * @throws Exception if the Booking object failed the validator
     */
    @POST
    @Operation(summary = "Create a new TravelAgentBooking", description = "Add a new three commodities Booking to the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Bookings created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid JSON supplied in request body"),
            @APIResponse(responseCode = "409", description = "JSON supplied in request body conflicts with an existing Booking"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response createBooking(
    		@Parameter(description = "JSON representation of TravelAgent object to be added to the database", required = true)
    		TravelAgent travelAgent) {
    	
		Response.ResponseBuilder builder;
		
		
		Booking booking = new Booking();
//		booking.setId(null);
		booking.setCustomerId(travelAgent.getCustomerId());
		booking.setHotelId(travelAgent.getHotelId());
		booking.setBookingDate(travelAgent.getHotelDate());
		
		try {
			booking = bookingService.create(booking);
		} catch (CustomerIdNotFoundException cide) {
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("customerId", "Customer id does not exists");
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST);
		} catch (HotelIdNotFoundException hide) {
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("hotelId", "Hotel id does not exists"); 
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST);
		} catch (ConstraintViolationException ce) {
            //Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();

            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);

        } catch (UniqueHotelBookingDateException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("bookingDate", "That booking date is already booked, please use a unique hotel id and booking date");
            throw new RestServiceException("Bad Request", responseObj, Response.Status.CONFLICT, e);
 
        } catch (Exception e) {
            // Handle generic exceptions
        	log.info("Something went wrong!");
        	e.printStackTrace();
        	log.info(e.getClass().getName());
            throw new RestServiceException(e);
        } 

		TravelAgentBooking travelAgentBooking = new TravelAgentBooking();
		log.info("Processing travelAgentService...");
		try {
			travelAgentBooking = travelAgentService.create(travelAgent);			
		} catch(ClientWebApplicationException e) {
			log.severe("TravelAgentBookingService");
        	log.severe(e.toString());
        	log.severe("Service Response Code: " + e.getResponse().getStatusInfo().toEnum().name());
            throw new RestServiceException("External Service having difficulties", 
            		e.getResponse().readEntity(RestServiceException.class).getReasons(), 
            		Response.Status.BAD_REQUEST);
        } catch (Exception e) {
            // Handle generic exceptions
        	e.printStackTrace();
            throw new RestServiceException(e);
        } finally {
        	if (
        			travelAgentBooking.getFlightId() == null || 
        			travelAgentBooking.getTaxiId() == null) {
        		log.info("Something went wrong!");
        		try {
					bookingService.delete(booking);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
        	}	
        }

		travelAgentBooking.setHotelId(booking.getId());
		
		try {
			travelAgentBooking = travelAgentBookingService.create(travelAgentBooking);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
        	throw new RestServiceException(e);
		}

	    builder = Response.status(Response.Status.CREATED).entity(travelAgentBooking);

		return builder.build();
    }
    
    /**
	* <p>Deletes a booking using the ID provided. If the ID is not present then nothing can be deleted.</p>
	*
	* <p>Will return a JAX-RS response with either 204 NO CONTENT or with a map of fields, and related errors.</p>
	*
	* @param id The Long parameter value provided as the id of the Booking to be deleted
	* @return A Response indicating the outcome of the delete operation
	*/
    @DELETE
    @Path("/{id:[0-9]+}")
    @Operation(summary = "Delete a TravelAgentBooking by id", description = "Delete a three commodities Booking from the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "The bookings has been successfully deleted"),
            @APIResponse(responseCode = "404", description = "Bookings with id not found"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response deleteBooking(
            @Parameter(description = "Id of Bookings to be deleted", required = true)
            @Schema(minimum = "0")
            @PathParam("id")
            Long id) throws Exception {

        Response.ResponseBuilder builder;
        
        TravelAgentBooking travelAgentBooking = travelAgentBookingService.findById(id);

        if (travelAgentBooking == null) {
            // Verify that the booking exists. Return 404, if not present.
            throw new RestServiceException("No TravelAgentBooking with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }
        travelAgentService.delete(travelAgentBooking);
 
    	travelAgentBookingService.delete(travelAgentBooking);

        try {
			Booking booking = bookingService.findById(travelAgentBooking.getHotelId());
			bookingService.delete(booking);
	    } catch(Exception e){
	    	log.info("bookingService");
		}
        
        builder = Response.noContent();
        log.info("deleteBooking completed. TravelAgentBooking = " + travelAgentBooking);

        return builder.build();
    }
}
