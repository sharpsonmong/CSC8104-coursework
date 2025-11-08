package uk.ac.newcastle.enterprisemiddleware.hotel;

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

import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

@Path("/hotels")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HotelRestService {
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    HotelService service;
    
    /**
     * <p>Return all the Hotels. They are sorted alphabetically by name.</p>
     * @return A Response containing a list of Hotels
     */
    @GET
    @Operation(summary = "Fetch all Hotels", description = "Returns a JSON array of all stored Hotels objects.")
    public Response retrieveAllHotels() {
    	log.info("Fetching all Hotel");
    	List<Hotel> hotels = service.findAllOrderedByName();

        return Response.ok(hotels).build();
    }
    
    
    /**
     * <p>Creates a new hotel from the values provided. Performs validation and will return a JAX-RS response with
     * either 201 (Resource created) or with a map of fields, and related errors.</p>
     *
     * @param contact The Hotel object, constructed automatically from JSON input, to be <i>created</i> via
     * {@link HotelService#create(Hotel)}
     * @return A Response indicating the outcome of the create operation
     * @throws Exception if the Hotel object failed the validator
     */
    @POST
    @Operation(summary = "Create a new Hotel", description = "Add a new Hotel to the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Hotel created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid Hotel supplied in request body"),
            @APIResponse(responseCode = "409", description = "Hotel supplied in request body conflicts with an existing Hotel"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response createHotel(
    		@Parameter(description = "JSON representation of Hotel object to be added to the database", required = true)
    		Hotel hotel) throws Exception {
    	
		if (hotel == null) {
		    throw new RestServiceException("Bad Request", Response.Status.BAD_REQUEST);
		}
		
		Response.ResponseBuilder builder;
		
		try {
		    // Clear the ID if accidentally set
			hotel.setId(null);
		
		    // Go add the new Hotel.
		    service.create(hotel);
		
		    // Create a "Resource Created" 201 Response and pass the contact back in case it is needed.
		    builder = Response.status(Response.Status.CREATED).entity(hotel);
		
		
		} catch (ConstraintViolationException ce) {
            //Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();

            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);

        } catch (UniquePhoneNumberException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("phoneNumber", "That phoneNumber is already used, please use a unique phoneNumber");
            throw new RestServiceException("Bad Request", responseObj, Response.Status.CONFLICT, e);
 
        } catch (Exception e) {
            // Handle generic exceptions
        	e.printStackTrace();
            throw new RestServiceException(e);
        }
        
        log.info("createHotel completed. Hotel = " + hotel.toString());
        return builder.build();
		    	
    }
    
    /**
     * <p>Deletes a hotel using the ID provided. If the ID is not present then nothing can be deleted.</p>
     *
     * <p>Will return a JAX-RS response with either 204 NO CONTENT or with a map of fields, and related errors.</p>
     *
     * @param id The Long parameter value provided as the id of the Hotel to be deleted
     * @return A Response indicating the outcome of the delete operation
     */
    @DELETE
    @Path("/{id:[0-9]+}")
    @Operation(summary = "Delete a Hotel by id", description = "Delete a Hotel from the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "The hotel has been successfully deleted"),
            @APIResponse(responseCode = "404", description = "Hotel with id not found"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response deleteHotel(
            @Parameter(description = "Id of Hotel to be deleted", required = true)
            @Schema(minimum = "0")
            @PathParam("id")
            long id) {

        Response.ResponseBuilder builder;

        Hotel hotel = service.findById(id);
        if (hotel == null) {
            // Verify that the hotel exists. Return 404, if not present.
            throw new RestServiceException("No Hotel with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }

        try {
            service.delete(hotel);

            builder = Response.noContent();

        } catch (Exception e) {
            // Handle generic exceptions
        	e.printStackTrace();
            throw new RestServiceException(e);
        }
        log.info("deleteHotel completed. Hotel = " + hotel.toString());
        return builder.build();
    }
}
