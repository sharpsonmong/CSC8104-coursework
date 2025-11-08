package uk.ac.newcastle.enterprisemiddleware.taxi;

import java.util.List;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/bookings")
@RegisterRestClient(configKey = "taxi-api")
public interface TaxiBookingService {

	@GET
	@Path("/customers/{id:[0-9]+}")
	List<TaxiBooking> getBooking(@PathParam("id") Long id);
	
	@POST
	TaxiBooking createBooking(TaxiBooking booking);
	
	@DELETE
	@Path("/{id:[0-9]+}")
	Response deleteBooking(@PathParam("id") Long id);
}
