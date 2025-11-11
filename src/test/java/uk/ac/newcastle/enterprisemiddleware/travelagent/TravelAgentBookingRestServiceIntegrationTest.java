package uk.ac.newcastle.enterprisemiddleware.travelagent;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.hotel.Hotel;
import uk.ac.newcastle.enterprisemiddleware.hotel.HotelService;

@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestHTTPEndpoint(TravelAgentBookingRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class TravelAgentBookingRestServiceIntegrationTest {

	@Inject
	UserTransaction userTransaction;
	
	@Inject
	private CustomerService CS;
	private static Customer customer1;
	private static Customer customer2;
	
	@Inject
	private HotelService HS;
	private static Hotel hotel1;
	private static Hotel hotel2;
	
	private static TravelAgent travelAgent1;
	private static TravelAgent travelAgent2;
	private static TravelAgent travelAgent3;
	
	private static TravelAgentBooking travelAgentBooking1;

	
	private static SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
	private static Date date1;
	private static Date date2;
	private static Date date3;
	
	@BeforeAll
	public void setup() throws ParseException{
		customer1 = new Customer();
		customer1.setName("Test");
		customer1.setEmail("valid33@email.com");
		customer1.setPhoneNumber("01113335557");
		
		customer2 = new Customer();
		customer2.setName("Test");
		customer2.setEmail("valid44@email.com");
		customer2.setPhoneNumber("01113335557");
		
		hotel1 = new Hotel();
		hotel1.setName("Test");
		hotel1.setPhoneNumber("01113335577");
		hotel1.setPostcode("123456");
		
		hotel2 = new Hotel();
		hotel2.setName("Test");
		hotel2.setPhoneNumber("01113335567");
		hotel2.setPostcode("123456");
		
		date1 = formatter.parse("2030-01-01");
		date2 = formatter.parse("2030-01-02");
		date3 = formatter.parse("2030-01-03");
	}
	
	@Test
    @Order(1)
    public void testCreateBooking() throws Exception {
    	try {
    		userTransaction.begin();
    		
    		customer1 = CS.create(customer1);
    		customer2 = CS.create(customer2);
    		
    		hotel1 = HS.create(hotel1);
    		hotel2 = HS.create(hotel2);
    		
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
			userTransaction.rollback();
    	}
    	
    	travelAgent1 = new TravelAgent();
    	travelAgent1.setCustomerId(customer1.getId());
    	travelAgent1.setHotelId(hotel1.getId());
    	travelAgent1.setHotelDate(date1);
    	travelAgent1.setFlightId(1L);
    	travelAgent1.setFlightDate(date1);
    	travelAgent1.setTaxiId(1L);
    	travelAgent1.setTaxiDate(date1);
    	
    	Response response1 = given().
                contentType(ContentType.JSON).
                body(travelAgent1).
        when()
                .post().
        then().
                statusCode(201).
                extract().response();
    	travelAgentBooking1 = response1.body().as(TravelAgentBooking.class);
    	
    	travelAgent2 = new TravelAgent();
    	travelAgent2.setCustomerId(customer1.getId());
    	travelAgent2.setHotelId(hotel1.getId());
    	travelAgent2.setHotelDate(date2);
    	travelAgent2.setFlightId(1L);
    	travelAgent2.setFlightDate(date2);
    	travelAgent2.setTaxiId(1L);
    	travelAgent2.setTaxiDate(date2);
    	
    	given().
                contentType(ContentType.JSON).
                body(travelAgent2).
        when()
                .post().
        then().
                statusCode(201);

    	travelAgent3 = new TravelAgent();
    	travelAgent3.setCustomerId(customer2.getId());
    	travelAgent3.setHotelId(hotel1.getId());
    	travelAgent3.setHotelDate(date3);
    	travelAgent3.setFlightId(1L);
    	travelAgent3.setFlightDate(date3);
    	travelAgent3.setTaxiId(1L);
    	travelAgent3.setTaxiDate(date3);
    	
    	given().
                contentType(ContentType.JSON).
                body(travelAgent3).
        when()
                .post().
        then().
                statusCode(201);
	}
	
	@Test
    @Order(2)
    public void testGetBooking() {
    	Response response = when()
                .get().
        then().
                statusCode(200).
                extract().response();
        
    	TravelAgentBooking[] result = response.body().as(TravelAgentBooking[].class);

        assertEquals(3, result.length);
	}
	
    @Test
    @Order(3)
    public void testGetBookingByCustomerId() {
    	Response response = when()
                .get("customer-id/"+ customer1.getId()).
        then().
                statusCode(200).
                extract().response();
        
    	TravelAgentBooking[] result = response.body().as(TravelAgentBooking[].class);

        System.out.println(result[0]);
        assertEquals(2, result.length);
        assertTrue(travelAgentBooking1.equals(result[0]), "Booking is not equal");
	}
    
    @Test
    @Order(4)
    public void testDeleteBooking() {
        when().
		        delete(travelAgentBooking1.getId().toString()).
		then().
		        statusCode(204);
    }
    
    @Test
    @Order(5)
    public void deleteCustomer() throws Exception {
    	try {
    		userTransaction.begin();
        	CS.delete(customer1);
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}
    }
    
    @Test
    @Order(6)
    public void testDeleteCustomer() throws Exception{    	
    	when().
		        get("customer-id/"+ customer1.getId()).
		then().
		        statusCode(404).
		        body(containsString("No TravelAgentBooking with the customer id"));
    }
    
    
    @Test
    @Order(7)
    public void testInvalidHotelBooking() {
    	travelAgent1 = new TravelAgent();
    	travelAgent1.setCustomerId(customer2.getId());
    	travelAgent1.setHotelId(0L);
    	travelAgent1.setHotelDate(date1);
    	travelAgent1.setFlightId(1L);
    	travelAgent1.setFlightDate(date1);
    	travelAgent1.setTaxiId(1L);
    	travelAgent1.setTaxiDate(date1);
    	
    	given().
			contentType(ContentType.JSON).
			body(travelAgent1).
		when().
				post().
		then().
				statusCode(400).
		body("reasons.hotelId", containsString("Hotel id does not exists"));

    }
    
    @Test
    @Order(8)
    public void testInvalidFlightBooking() {
    	travelAgent1 = new TravelAgent();
    	travelAgent1.setCustomerId(customer2.getId());
    	travelAgent1.setHotelId(hotel1.getId());
    	travelAgent1.setHotelDate(date1);
    	travelAgent1.setFlightId(0L);
    	travelAgent1.setFlightDate(date1);
    	travelAgent1.setTaxiId(1L);
    	travelAgent1.setTaxiDate(date1);
    	
    	given().
			contentType(ContentType.JSON).
			body(travelAgent1).
		when().
				post().
		then().
				statusCode(400);
    }
    
    @Test
    @Order(9)
    public void testInvalidTaxiBooking() {
    	travelAgent1 = new TravelAgent();
    	travelAgent1.setCustomerId(customer2.getId());
    	travelAgent1.setHotelId(hotel1.getId());
    	travelAgent1.setHotelDate(date1);
    	travelAgent1.setFlightId(1L);
    	travelAgent1.setFlightDate(date1);
    	travelAgent1.setTaxiId(0L);
    	travelAgent1.setTaxiDate(date1);
    	
    	given().
			contentType(ContentType.JSON).
			body(travelAgent1).
		when().
				post().
		then().
				statusCode(400);
    }
    
    @Test
    @Order(10)
    public void testInvalidCustomerBooking() {
    	travelAgent1 = new TravelAgent();
    	travelAgent1.setCustomerId(0L);
    	travelAgent1.setHotelId(hotel1.getId());
    	travelAgent1.setHotelDate(date1);
    	travelAgent1.setFlightId(1L);
    	travelAgent1.setFlightDate(date1);
    	travelAgent1.setTaxiId(1L);
    	travelAgent1.setTaxiDate(date1);
    	
    	given().
			contentType(ContentType.JSON).
			body(travelAgent1).
		when().
				post().
		then().
				statusCode(400).
		body("reasons.customerId", containsString("Customer id does not exists"));
    }
    
    @Test
    @Order(11)
    public void deleteHotel() throws Exception {
    	try {
    		userTransaction.begin();
        	HS.delete(hotel2);
        	userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}
    }
    
    @Test
    @Order(12)
    public void testDeleteHotel() throws Exception {
    	Response response = when()
                .get().
        then().
                statusCode(200).
                extract().response();
        
    	TravelAgentBooking[] result = response.body().as(TravelAgentBooking[].class);

        assertEquals(1, result.length);
    }
    
    @Test
    @Order(13)
    public void testGetBookingByInvalidCustomerId() {
    	when()
                .get("customer-id/"+ 0).
        then().
                statusCode(404).
                body(containsString("No TravelAgentBooking with the customer id"));

    }
    
    @Test
    @Order(14)
    public void testInvalidDelete() throws Exception {
		when()
		        .delete("/0").
		then().
		        statusCode(404);
		
    	try {
    		userTransaction.begin();
    		CS.delete(customer1);
    		CS.delete(customer2);
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}
    	
    	try {
    		userTransaction.begin();
    		HS.delete(hotel1);
    		HS.delete(hotel2);
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}
    }
}
