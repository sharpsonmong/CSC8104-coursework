package uk.ac.newcastle.enterprisemiddleware.customer;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.parallel.Isolated;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.*;

@QuarkusTest
@Isolated
@TestHTTPEndpoint(CustomerRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class CustomerRestServiceIntegrationTest {
	
	private static Customer customer;
	
	@BeforeAll
	static void setup() {
		customer = new Customer();
		customer.setName("Test");
		customer.setEmail("valid@email.com");
		customer.setPhoneNumber("01113335557");
	}
	
    @Test
    @Order(1)
    public void testCreateCustomer() {
        Response response = given().
                contentType(ContentType.JSON).
                body(customer).
        when()
                .post().
        then().
                statusCode(201).
                extract().response();
        customer  = response.body().as(Customer.class);
    }
    
    @Test
    @Order(2)
    public void testGetCustomers() {
        Response response = when().
                get().
        then().
                statusCode(200).
                extract().response();

        Customer[] result = response.body().as(Customer[].class);

        System.out.println(result[0]);

        assertEquals(1, result.length);
        assertTrue(customer.getName().equals(result[0].getName()), "Name not equal");
        assertTrue(customer.getEmail().equals(result[0].getEmail()), "Email not equal");
        assertTrue(customer.getPhoneNumber().equals(result[0].getPhoneNumber()), "Phone number not equal");
    }
    
    @Test
    @Order(3)
    public void testDuplicateEmail() {
        given().
                contentType(ContentType.JSON).
                body(customer).
        when().
                post().
        then().
                statusCode(409).
                body("reasons.email", containsString("email is already used"));
    }
    
    @Test
    @Order(4)
    public void testEmptyCustomerValidation() {
    	Customer customer1 = new Customer();
        given().
                contentType(ContentType.JSON).
                body(customer1).
        when()
                .post().
        then().
                statusCode(400).
                body("reasons.phoneNumber", containsString("must not be empty")).
            	and().body("reasons.email", containsString("must not be empty")).
            	and().body("reasons.name", containsString("must not be empty"));
    }
    
    @Test
    @Order(5)
    public void testCustomerValidation() {
    	Customer customer1 = new Customer();
    	customer1.setName("!@#");
    	customer1.setEmail("email.com");
    	customer1.setPhoneNumber("1113335557");
    	given().
    	contentType(ContentType.JSON).
    	body(customer1).
    	when()
    	.post().
    	then().
    	statusCode(400).
    	body("reasons.phoneNumber", containsString("must start with 0")).
    	and().body("reasons.email", containsString("must be in the format of name@domain.com")).
    	and().body("reasons.name", containsString("non-empty alphabetical string"));
    }
    
    @Test
    @Order(6)
    public void testCustomerValidation2() {
    	Customer customer1 = new Customer();
    	customer1.setName("abcde".repeat(11));
    	customer1.setEmail("dxchgjhj");
    	customer1.setPhoneNumber("0sds13335557");
    	given().
    	contentType(ContentType.JSON).
    	body(customer1).
    	when()
    	.post().
    	then().
    	statusCode(400).
    	body("reasons.phoneNumber", containsString("contains only digits")).
    	and().body("reasons.email", containsString("must be in the format of name@domain.com")).
    	and().body("reasons.name", containsString("size must be between 1 and 50"));
    }
    
    @Test
    @Order(7)
    public void testDeleteCustomer() {
    	when()
    	.delete(customer.getId().toString()).
    	then().
    	statusCode(204);
    }
    
    @Test
    @Order(8)
    public void testDeleteInvalidCustomer() {
    	when()
    	.delete("0").
    	then().
    	statusCode(404).
        body(containsString("No Customer with the id"));
    }
}
