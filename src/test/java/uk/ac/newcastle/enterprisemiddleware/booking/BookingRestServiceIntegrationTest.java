package uk.ac.newcastle.enterprisemiddleware.booking;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.UserTransaction;

import static org.hamcrest.CoreMatchers.containsString;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.parallel.Isolated;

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
@TestHTTPEndpoint(BookingRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class BookingRestServiceIntegrationTest {
	
	@Inject
	@Named("logger")
	Logger log;

	@Inject
	private UserTransaction userTransaction;
	
	@Inject
	private CustomerService CS;
	private static Customer customer1;
	private static Customer customer2;
	
	@Inject
	private HotelService HS;
	private static Hotel hotel1;
	private static Hotel hotel2;
	
	private static Booking booking1;
	private static Booking booking2;
	private static Booking booking3;
	private static Booking booking4;
	
	private static SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
	private static Date date;
	private static Date date2;
	
	@BeforeAll
	public void setup() throws ParseException{
		customer1 = new Customer();
		customer1.setName("Test");
		customer1.setEmail("valid11@email.com");
		customer1.setPhoneNumber("01113335557");
		
		customer2 = new Customer();
		customer2.setName("Test");
		customer2.setEmail("valid22@email.com");
		customer2.setPhoneNumber("01113335557");
		
		hotel1 = new Hotel();
		hotel1.setName("Test");
		hotel1.setPhoneNumber("01113335577");
		hotel1.setPostcode("123456");
		
		hotel2 = new Hotel();
		hotel2.setName("Test");
		hotel2.setPhoneNumber("01113335567");
		hotel2.setPostcode("123456");
		
		booking1 = new Booking();
		booking2 = new Booking();
		booking3 = new Booking();
		booking4 = new Booking();
		
		date = formatter.parse("2030-01-01");
		date2 = formatter.parse("2030-01-02");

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
    	
		booking1.setCustomerId(customer1.getId());
		booking1.setHotelId(hotel1.getId());
		booking1.setBookingDate(date);
		
		booking2.setCustomerId(customer2.getId());
		booking2.setHotelId(hotel2.getId());
		booking2.setBookingDate(date);

		booking3.setCustomerId(customer1.getId());
		booking3.setHotelId(hotel1.getId());
		booking3.setBookingDate(date2);
		
		booking4.setCustomerId(customer2.getId());
		booking4.setHotelId(hotel2.getId());
		booking4.setBookingDate(date2);


		Response response1 = given().
                contentType(ContentType.JSON).
                body(booking1).
        when()
                .post().
        then().
                statusCode(201).
                extract().response();
		booking1 = response1.body().as(Booking.class);
        
		Response response2 = given().
				contentType(ContentType.JSON).
				body(booking2).
				when()
				.post().
				then().
				statusCode(201).
				extract().response();
		booking2 = response2.body().as(Booking.class);

		Response response3 = given().
		        contentType(ContentType.JSON).
		        body(booking3).
		when()
		        .post().
		then().
		        statusCode(201).
                extract().response();
		booking3 = response3.body().as(Booking.class);
		
		Response response4 = given().
		        contentType(ContentType.JSON).
		        body(booking4).
		when()
		        .post().
		then().
		        statusCode(201).
                extract().response();
		booking4 = response4.body().as(Booking.class);
    }
    
    @Test
    @Order(2)
    public void testGetBooking() {
    	Response response = when()
                .get().
        then().
                statusCode(200).
                extract().response();
        
        Booking[] result = response.body().as(Booking[].class);

        assertEquals(4, result.length);
    }
    
    @Test
    @Order(2)
    public void testGetBookingByCustomerId() {
    	Response response = when()
                .get("customer-id/"+ customer1.getId()).
        then().
                statusCode(200).
                extract().response();
        
        Booking[] result = response.body().as(Booking[].class);

        System.out.println(result[0]);

        assertEquals(2, result.length);
        assertTrue(booking1.getCustomerId().equals(result[0].getCustomerId()), "Customer id not equal");
        assertTrue(booking1.getHotelId().equals(result[0].getHotelId()), "Hotel id not equal");
        assertTrue(booking1.getBookingDate().equals(result[0].getBookingDate()), "Booking date not equal");
    }
    
    @Test
    @Order(3)
    public void testDeleteBooking() {
        when().
                delete(booking1.getId().toString()).
        then().
                statusCode(204);
    }
    
    @Test
    @Order(4)
    public void testDeleteCustomer() throws Exception {
    	try {
    		userTransaction.begin();
        	CS.delete(customer1);
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}

    	when()
                .get("customer-id/"+ customer1.getId()).
        then().
                statusCode(404).
                body(containsString("No Booking with the customer id"));
    }
	
    @Test
    @Order(5)
    public void testDeleteHotel() throws Exception {
    	try {
    		userTransaction.begin();
        	HS.delete(hotel2);
        	userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}

    	Response response = when()
                .get().
        then().
                statusCode(200).
                extract().response();
        
        Booking[] result = response.body().as(Booking[].class);

        assertEquals(0, result.length);
    }
    
    @Test
    @Order(6)
    public void testInvalidBooking() {
    	given().
	        contentType(ContentType.JSON).
	        body("").
		when()
		        .post().
		then().
		        statusCode(400);
    }
    
    @Test
    @Order(7)
    public void testDuplicateBooking() throws ParseException {
    	Date date = formatter.parse("2030-01-10");		
		booking1.setCustomerId(customer2.getId());
		booking1.setHotelId(hotel1.getId());
		booking1.setBookingDate(date);
		
		booking2.setCustomerId(customer2.getId());
		booking2.setHotelId(hotel1.getId());
		booking2.setBookingDate(date);
		
		given().
                contentType(ContentType.JSON).
                body(booking1).
        when()
                .post().
        then().
                statusCode(201);
        
		given().
				contentType(ContentType.JSON).
				body(booking2).
				when()
				.post().
				then().
				statusCode(409).
				body("reasons.bookingDate", containsString("That booking date is already booked"));
    }
    
    @Test
    @Order(8)
    public void testInvalidCustomerBooking() {
		booking1.setCustomerId(0L);
		booking1.setHotelId(hotel1.getId());
		booking1.setBookingDate(date);
        
		given().
				contentType(ContentType.JSON).
				body(booking1).
				when()
				.post().
				then().
				statusCode(400).
				body("reasons.customerId", containsString("Customer id does not exists"));
    }
    
    @Test
    @Order(9)
    public void testInvalidHotelBooking() {
		booking1.setCustomerId(customer2.getId());
		booking1.setHotelId(0L);
		booking1.setBookingDate(date);
        
		given().
				contentType(ContentType.JSON).
				body(booking1).
				when()
				.post().
				then().
				statusCode(400).
				body("reasons.hotelId", containsString("Hotel id does not exists"));
    }
    
    @Test
    @Order(10)
    public void testGetBookingByInvalidCustomerId() {
        
    	when()
                .get("customer-id/"+ 0).
        then().
                statusCode(404).
                body(containsString("No Booking with the customer id"));
    	
    }
    
    @Test
    @Order(11)
    public void testInvalidDelete() {
		when()
		        .delete("/0").
		then().
		        statusCode(404);
    }
    
    @Test
    @Order(12)
    public void cleanUp() throws Exception{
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
