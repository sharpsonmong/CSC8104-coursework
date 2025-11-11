package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingService;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.hotel.Hotel;
import uk.ac.newcastle.enterprisemiddleware.hotel.HotelService;

@QuarkusTest
@TestHTTPEndpoint(GuestBookingRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class GuestBookingRestServiceIntegrationTest {

	@Inject
	private UserTransaction userTransaction;
	
	@Inject
	private HotelService HS;
	
	@Inject 
	private CustomerService CS;
	
	@Inject
	private BookingService BS;
	
	private static Customer customer1;
	private static Customer customer2;
	private static Hotel hotel;
	private static Booking booking;
	
	private static SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
	private static Date date;
	
	@Test
    @Order(1)
    public void testCreateBooking() throws Exception {
		customer1 = new Customer();
		customer1.setName("Test");
		customer1.setEmail("valid22@email.com");
		customer1.setPhoneNumber("01113335557");
		
		hotel = new Hotel();
		hotel.setName("Test");
		hotel.setPhoneNumber("01113335577");
		hotel.setPostcode("123456");
		
    	try {
    		userTransaction.begin();
    		hotel = HS.create(hotel);    		
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}

		try {
			date = formatter.parse("2030-01-01");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    	booking = new Booking();
		booking.setCustomerId(customer1.getId());
		booking.setHotelId(hotel.getId());
		booking.setBookingDate(date);
		
		GuestBooking GB = new GuestBooking();
		GB.setCustomer(customer1);
		GB.setBooking(booking);
		
		given().
		        contentType(ContentType.JSON).
		        body(GB).
		when()
		        .post().
		then().
		        statusCode(201);
		
	}
	
	@Test
    @Order(2)
    public void testCreateEmptyBooking() {
		given().
			contentType(ContentType.JSON).
	        body("").
		when()
		        .post().
		then().
		        statusCode(400);
	}
	
	@Test
    @Order(3)
    public void testInvalidCustomer() {
    	booking = new Booking();
		booking.setCustomerId(customer1.getId());
		booking.setHotelId(hotel.getId());
		booking.setBookingDate(date);
		
		GuestBooking GB = new GuestBooking();
		GB.setCustomer(customer1);
		GB.setBooking(booking);
		
		given().
		        contentType(ContentType.JSON).
		        body(GB).
		when()
		        .post().
		then().
		        statusCode(409).
		        body("reasons.email", containsString("That email is already used"));
	}
	
	@Test
    @Order(3)
    public void testInvalidHotel() {
		customer2 = new Customer();
		customer2.setName("Test");
		customer2.setEmail("valid222@email.com");
		customer2.setPhoneNumber("01113335557");
		
    	booking = new Booking();
		booking.setCustomerId(customer2.getId());
		booking.setHotelId(0L);
		booking.setBookingDate(date);
		
		GuestBooking GB = new GuestBooking();
		GB.setCustomer(customer2);
		GB.setBooking(booking);
		
		given().
		        contentType(ContentType.JSON).
		        body(GB).
		when()
		        .post().
		then().
		        statusCode(400).
		        body("reasons.hotelId", containsString("Hotel id does not exists"));
		
		assertEquals(1, CS.findAllOrderedByName().size());
		assertEquals(1, BS.findAllOrderedByDate().size());
	}
	
	@Test
    @Order(4)
    public void testInvalidBookingDate() throws Exception{
		customer2 = new Customer();
		customer2.setName("Test");
		customer2.setEmail("valid222@email.com");
		customer2.setPhoneNumber("01113335557");
		
    	booking = new Booking();
		booking.setCustomerId(customer2.getId());
		booking.setHotelId(hotel.getId());
		booking.setBookingDate(date);
		
		GuestBooking GB = new GuestBooking();
		GB.setCustomer(customer2);
		GB.setBooking(booking);
		
		given().
		        contentType(ContentType.JSON).
		        body(GB).
		when()
		        .post().
		then().
		        statusCode(409).
		        body("reasons.bookingDate", containsString("That booking date is already booked"));
		
		assertEquals(1, CS.findAllOrderedByName().size());
		assertEquals(1, BS.findAllOrderedByDate().size());
		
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
    		HS.delete(hotel);    		
    		userTransaction.commit();
    	} catch(Exception e) {
    		e.printStackTrace();
    		userTransaction.rollback();
    	}
    	
	}
}
