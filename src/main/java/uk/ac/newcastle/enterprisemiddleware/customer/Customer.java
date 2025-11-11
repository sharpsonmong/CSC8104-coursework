package uk.ac.newcastle.enterprisemiddleware.customer;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentBooking;


/**
 * <p>This class represents the Hotel Object</p>
 */
@Entity
@NamedQueries({
    @NamedQuery(name = Customer.FIND_ALL, query = "SELECT c FROM Customer c ORDER BY c.name"),
    @NamedQuery(name = Customer.FIND_BY_EMAIL, query = "SELECT c FROM Customer c WHERE c.email = :email")

})
@Table(name = "customer", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Customer implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public static final String FIND_ALL = "Customer.findAll";
    public static final String FIND_BY_EMAIL = "Customer.findByEmail";

    @OneToMany
    @JsonIgnore
    @JoinColumn(name = "customer_id", insertable=false, updatable=false)
    private List<TravelAgentBooking> travelAgentBooking;

	@Id
    @SequenceGenerator(name = "cust_seq", sequenceName = "cust_seq", initialValue = 1, allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator="cust_seq")
    private Long id;
    
    @NotEmpty
    @Size(min = 1, max = 50)
    @Pattern(regexp = "[A-Za-z \']+", message = "Name must be non-empty alphabetical string less than 50 characters in length")
    @Column(name = "name")
    private String name;
    
    @NotEmpty
    @Email(message = "The email address must be in the format of name@domain.com")
    private String email;
    
    @NotEmpty
    @Pattern(regexp = "^0[0-9]{10}$", message = "Phone Number must start with 0 and contains only digits and is 11 characters")
    @Column(name = "phone_number")
    private String phoneNumber;
    
    public List<TravelAgentBooking> getTravelAgentBooking() {
		return travelAgentBooking;
	}

	public void setTravelAgentBooking(List<TravelAgentBooking> travelAgentBooking) {
		this.travelAgentBooking = travelAgentBooking;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer customer = (Customer) o;
        return name.equals(customer.name)  &&
        		email.equals(customer.email) &&
        		phoneNumber.equals(customer.phoneNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name, email, phoneNumber);
    }
    
    @Override
    public String toString() {
    	return "Id: " + this.getId() + 
    			";Name: " + this.getName() + 
    			";Email: " + this.getEmail() +
    			";Phone Number: " + this.getPhoneNumber();
    }
}
