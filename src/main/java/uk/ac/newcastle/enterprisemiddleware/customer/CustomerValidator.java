package uk.ac.newcastle.enterprisemiddleware.customer;

import java.util.HashSet;
import java.util.Set;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;
import javax.validation.Validator;


/**
 * <p>This class provides methods to check Customer objects against arbitrary requirements.</p>
 *
 */
@ApplicationScoped
public class CustomerValidator {
    @Inject
    Validator validator;

    @Inject
    CustomerRepository crud;
    
    /**
     * <p>Validates the given Customer object and throws validation exceptions based on the type of error. If the error is standard
     * bean validation errors then it will throw a ConstraintValidationException with the set of the constraints violated.<p/>
     *
     * @param customer The Customer object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws ValidationException If contact with the same email already exists
     */
    void validateCustomer(Customer customer) throws ConstraintViolationException, ValidationException {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }
        
        if (emailAlreadyExists(customer.getEmail())) {
            throw new UniqueEmailException("Unique Email Violation");
        }
    }
    
    /**
     * <p>Checks if a customer with the same email address is already registered. This is the only way to easily capture the
     * "@UniqueConstraint(columnNames = "email")" constraint from the Customer class.</p>
     *
     *
     * @param email The email to check is unique
     * @return boolean which represents whether the email was found
     */
    boolean emailAlreadyExists(String email) {
        Customer customer = null;
        try {
        	customer = crud.findByEmail(email);
        } catch (NoResultException e) {
            // ignore
        }

        return customer != null;
    }
}
