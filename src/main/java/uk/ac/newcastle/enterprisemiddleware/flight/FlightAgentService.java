package uk.ac.newcastle.enterprisemiddleware.flight;

import java.util.List;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import uk.ac.newcastle.enterprisemiddleware.customer.Customer;

@Path("/customers")
@RegisterRestClient(configKey = "flight-api")
public interface FlightAgentService {
	
	@GET
	List<Customer> getCustomer();
	
	@POST
	Customer createCustomer(Customer customer);
	
	@DELETE
	@Path("/{id:[0-9]+}")
	Response deleteCustomer(@PathParam("id") Long id);
	
}