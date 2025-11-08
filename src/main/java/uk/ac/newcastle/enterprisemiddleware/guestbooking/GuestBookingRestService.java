package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.UserTransaction;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingService;
import uk.ac.newcastle.enterprisemiddleware.booking.CustomerIdNotFoundException;
import uk.ac.newcastle.enterprisemiddleware.booking.HotelIdNotFoundException;
import uk.ac.newcastle.enterprisemiddleware.booking.UniqueHotelBookingDateException;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.customer.UniqueEmailException;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

@Path("/guest-booking")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GuestBookingRestService {
    @Inject
    @Named("logger")
    Logger log;
    
	@Inject
	UserTransaction userTransaction;

    @Inject
    BookingService bookingService;
    
	@Inject
	CustomerService customerService;
	
	@POST
    @Operation(summary = "Create a new GuestBooking", description = "Add a new Booking as guest to the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Booking created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid Guest Booking supplied in request body"),
            @APIResponse(responseCode = "409", description = "Booking supplied in request body conflicts with an existing Booking"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    public Response createBooking(
    		@Parameter(description = "JSON representation of GuestBooking object to be added to the database", required = true)
	GuestBooking guestBooking) throws Exception  {
		
		if (guestBooking == null) {
		    throw new RestServiceException("Bad Request", Response.Status.BAD_REQUEST);
		}
		
		Response.ResponseBuilder builder;
		

		
		try {
    		userTransaction.begin();
    		
    		Customer guest = guestBooking.getCustomer();
    		guest.setId(null);
			customerService.create(guest);
    		Booking booking = guestBooking.getBooking();
    		booking.setId(null);
    		booking.setCustomerId(guest.getId());
  
    		
    		bookingService.create(booking);
    		
    		userTransaction.commit();
    		
		    // Create a "Resource Created" 201 Response and pass the contact back in case it is needed.
		    builder = Response.status(Response.Status.CREATED).entity(booking);
	
    	} catch (ConstraintViolationException ce) {
            //Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();

            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
            	log.info(violation.getRootBeanClass().getSimpleName() + "Constraint Violation");
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
    		userTransaction.rollback();
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);

        } catch (UniqueEmailException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("email", "That email is already used, please use a unique email");
    		userTransaction.rollback();
            throw new RestServiceException("Bad Request", responseObj, Response.Status.CONFLICT, e);
        } catch (HotelIdNotFoundException hide) {
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("hotelId", "Hotel id does not exists"); 
    		userTransaction.rollback();
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST);
		}  catch (UniqueHotelBookingDateException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("bookingDate", "That booking date is already booked, please use a unique hotel id and booking date");
    		userTransaction.rollback();
            throw new RestServiceException("Bad Request", responseObj, Response.Status.CONFLICT, e);
        } catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    		throw new RestServiceException(e);
    	}
		
        log.info("createBooking completed. Booking = " + guestBooking);
        return builder.build();

	}
}
