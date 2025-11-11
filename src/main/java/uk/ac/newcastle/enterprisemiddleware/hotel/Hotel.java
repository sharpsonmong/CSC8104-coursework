package uk.ac.newcastle.enterprisemiddleware.hotel;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;


/**
 * <p>This class represents the Hotel Object</p>
 * 
 */
@Entity
@NamedQueries({
    @NamedQuery(name = Hotel.FIND_ALL, query = "SELECT c FROM Hotel c ORDER BY c.name"),
    @NamedQuery(name = Hotel.FIND_BY_EMAIL, query = "SELECT c FROM Hotel c WHERE c.phoneNumber =: phoneNumber"),
})
@Table(name = "hotel", uniqueConstraints = @UniqueConstraint(columnNames = "phone_number"))
public class Hotel implements Serializable{

	
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public static final String FIND_ALL = "Hotel.findAll";
    public static final String FIND_BY_EMAIL = "Hotel.findByPhoneNumber";


    @OneToMany
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "hotel_id", insertable=false, updatable=false)
    @JsonIgnore
    private List<Booking> bookings;

	@Id
    @SequenceGenerator(name = "hotel_seq", sequenceName = "hotel_seq", initialValue = 1, allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator="hotel_seq")
    private Long id;
    
    @NotEmpty
    @Size(min = 1, max = 50)
    @Pattern(regexp = "[A-Za-z \']+", message = "Name must be non-empty alphabetical string less than 50 characters in length")
    @Column(name = "name")
    private String name;
    
    @NotEmpty
    @Pattern(regexp = "^0[0-9]{10}$", message = "Phone Number must start with 0 and contains only digits and is 11 characters")
    @Column(name = "phone_number")
    private String phoneNumber;
    
    @NotEmpty
    @Size(min = 6, max = 6, message = "Postcode must be in 6 characters")
    @Pattern(regexp = "[A-Za-z0-9]+", message = "Postcode must be non-empty alpha-numerical string and is 6 characters")
    @Column(name = "postcode")
    private String postcode;
    
    public List<Booking> getBookings() {
		return bookings;
	}

	public void setBookings(List<Booking> bookings) {
		this.bookings = bookings;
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

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getPostcode() {
		return postcode;
	}

	public void setPostcode(String postcode) {
		this.postcode = postcode;
	}
    
	@Override
	public String toString() {
		return "Id: " + this.getId() +
				";Name: " + this.getName() + 
				";Phone Number: " + this.getPhoneNumber() + 
				";Postcode: " + this.getPostcode();
	}
}
