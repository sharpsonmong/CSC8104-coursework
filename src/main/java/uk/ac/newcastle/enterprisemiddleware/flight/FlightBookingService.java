package uk.ac.newcastle.enterprisemiddleware.flight;

import java.util.List;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/bookings")
@RegisterRestClient(configKey = "flight-api")
public interface FlightBookingService {

	@GET
	@Path("/customer-id/{id:[0-9]+}")
	List<FlightBooking> getBooking(@PathParam("id") Long id);
	
	@POST
	FlightBooking createBooking(FlightBooking booking);
	
	@DELETE
	@Path("/{id:[0-9]+}")
	Response deleteBooking(@PathParam("id") Long id);
}
