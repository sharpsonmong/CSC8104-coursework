package uk.ac.newcastle.enterprisemiddleware.taxi;

import java.util.List;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/customers")
@RegisterRestClient(configKey = "taxi-api")
public interface TaxiAgentService {
	
	@GET
	List<TaxiAgent> getTaxiAgent();
	
	@POST
	TaxiAgent createTaxiAgent(TaxiAgent taxiAgent);
	
	@DELETE
	@Path("/{id:[0-9]+}")
	Response deleteTaxiAgent(@PathParam("id") Long id);
	
}