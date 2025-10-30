package uk.ac.newcastle.enterprisemiddleware.booking;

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
import org.jboss.resteasy.reactive.Cache;

import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.hotel.HotelService;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

@Path("/bookings")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingRestService {
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    BookingService service;
    
	@Inject
	CustomerService cs;
	
	@Inject
	HotelService hs;
    
    /**
     * <p>Return all the Bookings. They are sorted alphabetically by name.</p>
     * @return A Response containing a list of Bookings
     */
    @GET
    @Operation(summary = "Fetch all Bookings", description = "Returns a JSON array of all stored Bookings objects.")
    public Response retrieveAllBookings() {
    	log.info("Fetching all Booking");
    	List<Booking> bookings = service.findAllOrderedByDate();

        return Response.ok(bookings).build();
    }
    
    /**
     * <p>Search for and return a Booking identified by cystomer id .<p/>
     *
     *
     * @param customerid The long parameter value provided as a Booking's customer id
     * @return A Response containing a single Booking
     */
    @GET
    @Cache
    @Path("/customer-id/{customerId:[0-9]+}")
    @Operation(
            summary = "Fetch a Booking by Customer id",
            description = "Returns a JSON array of all Booking object with the provided customer id."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description ="Booking found"),
            @APIResponse(responseCode = "404", description = "Booking with customer id not found")
    })
    public Response retrieveBookingsByCustomerId(
            @Parameter(description = "Customer id of Booking to be fetched", required = true)
            @Schema(minimum = "0")
            @PathParam("customerId")
            Long cust_id) {

        List<Booking> booking;
        booking = service.findAllByCustomerId(cust_id);
        if(booking.isEmpty()) {
        	
            // Verify that the booking exists. Return 404, if not present.
            throw new RestServiceException("No Booking with the customer id " + cust_id + " was found!", Response.Status.NOT_FOUND);
        }
        return Response.ok(booking).build();
    }

    
    /**
     * <p>Creates a new booking from the values provided. Performs validation and will return a JAX-RS response with
     * either 201 (Resource created) or with a map of fields, and related errors.</p>
     *
     * @param contact The Booking object, constructed automatically from JSON input, to be <i>created</i> via
     * {@link BookingService#create(Booking)}
     * @return A Response indicating the outcome of the create operation
     * @throws Exception if the Booking object failed the validator
     */
    @POST
    @Operation(description = "Add a new Booking to the database")
    @APIResponses(value = {
    		@APIResponse(responseCode = "201", description = "Booking created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid Booking supplied in request body"),
            @APIResponse(responseCode = "409", description = "Booking supplied in request body conflicts with an existing Booking"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response createBooking(
    		@Parameter(description = "JSON representation of Booking object to be added to the database", required = true)
    		Booking booking) throws Exception {
    	
		if (booking == null) {
		    throw new RestServiceException("Bad Request", Response.Status.BAD_REQUEST);
		}
		
		if (cs.findById(booking.getCustomerId()) == null){
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("customerId", "Customer id does not exists");
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST);

		}
		
		if (hs.findById(booking.getHotelId()) == null){
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("hotelId", "Hotel id does not exists"); 
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST);
		}
		
		Response.ResponseBuilder builder;
		
		try {
		    // Clear the ID if accidentally set
			booking.setId(null);
		
		    // Go add the new Booking.
		    service.create(booking);
		
		    // Create a "Resource Created" 201 Response and pass the contact back in case it is needed.
		    builder = Response.status(Response.Status.CREATED).entity(booking);
		
		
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
        	log.info(e.getClass().getName());
            throw new RestServiceException(e);
        }
        
        log.info("createBooking completed. Booking = " + booking);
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
    @Operation(description = "Delete a Booking from the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "The booking has been successfully deleted"),
            @APIResponse(responseCode = "404", description = "Booking with id not found"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response deleteBooking(
            @Parameter(description = "Id of Booking to be deleted", required = true)
            @Schema(minimum = "0")
            @PathParam("id")
            long id) {

        Response.ResponseBuilder builder;

        Booking booking = service.findById(id);
        if (booking == null) {
            // Verify that the booking exists. Return 404, if not present.
            throw new RestServiceException("No Booking with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }

        try {
            service.delete(booking);

            builder = Response.noContent();

        } catch (Exception e) {
            // Handle generic exceptions
            throw new RestServiceException(e);
        }
        log.info("deleteBooking completed. Booking = " + booking);
        return builder.build();
    }
}
