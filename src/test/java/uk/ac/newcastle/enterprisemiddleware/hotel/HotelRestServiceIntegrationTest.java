package uk.ac.newcastle.enterprisemiddleware.hotel;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@QuarkusTest
@TestHTTPEndpoint(HotelRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class HotelRestServiceIntegrationTest {

	private static Hotel hotel;
	
	@BeforeAll
	static void setup() {
		hotel = new Hotel();
		hotel.setName("Test");
		hotel.setPhoneNumber("01113335557");
		hotel.setPostcode("123456");
	}
	
    @Test
    @Order(1)
    public void testCreateHotel() {
        Response response = given().
                contentType(ContentType.JSON).
                body(hotel).
        when()
                .post().
        then().
                statusCode(201).
                extract().response();
        hotel  = response.body().as(Hotel.class);
    }
    
    @Test
    @Order(2)
    public void testGetHotels() {
        Response response = when().
                get().
        then().
                statusCode(200).
                extract().response();

        Hotel[] result = response.body().as(Hotel[].class);

        System.out.println(result[0]);

        assertEquals(1, result.length);
        assertTrue(hotel.getName().equals(result[0].getName()), "Hotel Name not equal");
        assertTrue(hotel.getPhoneNumber().equals(result[0].getPhoneNumber()), "Phone number not equal");
        assertTrue(hotel.getPostcode().equals(result[0].getPostcode()), "Postcode not equal");
    }
    
    
    @Test
    @Order(3)
    public void testDuplicatePhoneNumber() {
        given().
                contentType(ContentType.JSON).
                body(hotel).
        when().
                post().
        then().
                statusCode(409).
                body("reasons.phoneNumber", containsString("phoneNumber is already used"));
    }
    
    @Test
    @Order(4)
    public void testEmptyHotelValidation() {
    	Hotel hotel = new Hotel();
    	given().
    	contentType(ContentType.JSON).
    	body(hotel).
    	when()
    	.post().
    	then().
    	statusCode(400).
    	body("reasons.phoneNumber", containsString("must not be empty")).
        and().body("reasons.postcode", containsString("must not be empty")).
        and().body("reasons.name", containsString("must not be empty"));;
    }
    
    @Test
    @Order(5)
    public void testHotelValidation() {
    	Hotel hotel = new Hotel();
		hotel.setName("!@#$");
		hotel.setPhoneNumber("sdf1113335557");
		hotel.setPostcode("23456");
        given().
                contentType(ContentType.JSON).
                body(hotel).
        when()
                .post().
        then().
                statusCode(400).
                body("reasons.name", containsString("non-empty alphabetical string")).
        		and().body("reasons.phoneNumber", containsString("must start with 0")).
                and().body("reasons.postcode", containsString("Postcode must be in 6 characters"));
    }
    
    @Test
    @Order(6)
    public void testHotelValidation2() {
    	Hotel hotel = new Hotel();
		hotel.setName("abcde".repeat(11));
		hotel.setPhoneNumber("1113335557");
		hotel.setPostcode("!@#sdf");
        given().
                contentType(ContentType.JSON).
                body(hotel).
        when()
                .post().
        then().
                statusCode(400).
                body("reasons.phoneNumber", containsString("must start with 0")).
                and().body("reasons.postcode", containsString("non-empty alpha-numerical string")).
                and().body("reasons.name", containsString("size must be between 1 and 50"));
    }
    
    @Test
    @Order(7)
    public void testDeleteHotel() {
    	when()
    	.delete(hotel.getId().toString()).
    	then().
    	statusCode(204);
    }
    
    @Test
    @Order(8)
    public void testDeleteInvalidHotel() {
    	when()
    	.delete("0").
    	then().
    	statusCode(404).
        body(containsString("No Hotel with the id"));
    }
}
