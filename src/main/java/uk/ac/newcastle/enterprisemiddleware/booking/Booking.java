package uk.ac.newcastle.enterprisemiddleware.booking;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;

import javax.validation.constraints.*;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.hotel.Hotel;
import uk.ac.newcastle.enterprisemiddleware.travelagent.TravelAgentBooking;


/**
 * <p>This class represents the booking and linking to the customer 
 * who made the booking and to the item being booked.<p>
 * 
 * <p>The class also specifies how bookings are retrieved from the database (with @NamedQueries), and acceptable values
 * for Booking fields (with @NotNull, @Pattern etc...)<p/>
 */

@Entity
@NamedQueries({
	@NamedQuery(name = Booking.FIND_ALL, query = "SELECT c FROM Booking c ORDER BY c.bookingDate"),
	@NamedQuery(name = Booking.FIND_BY_CUSTOMERID, query = "SELECT c FROM Booking c WHERE c.customerId = :customerId ORDER BY c.bookingDate"),
	@NamedQuery(name = Booking.FIND_BY_HOTELID_AND_BOOKINGDATE, query = "SELECT c FROM Booking c WHERE c.hotelId = :hotelId AND c.bookingDate = :bookingDate")
})
@Table(name = "booking", uniqueConstraints = @UniqueConstraint(columnNames = {"hotel_id", "booking_date"}))
public class Booking implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public static final String FIND_ALL = "Booking.findAll";
	public static final String FIND_BY_CUSTOMERID = "Booking.findAllByCustomerId";
	public static final String FIND_BY_HOTELID_AND_BOOKINGDATE = "Booking.findByHotelIdAndBookingDate";
	
    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "hotel_id", insertable=false, updatable=false)
    @JsonIgnore
    private Hotel hotel;
    
    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "customer_id", insertable=false, updatable=false)
    @JsonIgnore
    private Customer customer;
    
    @OneToOne
    @JoinColumn(name = "id", insertable=false, updatable=false)
    @JsonIgnore
    private TravelAgentBooking travelAgentBooking;

	@Id
    @SequenceGenerator(name = "book_seq", sequenceName = "book_seq", initialValue = 1, allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator="book_seq")
    private Long id;
    
    @NotNull
    @Column(name = "customer_id")
    private Long customerId;
    
    @NotNull
    @Column(name = "hotel_id")
    private Long hotelId;
    
    @NotNull
    @Future(message = "Booking dates can not be in the past.")
    @Column(name = "booking_date")
    @Temporal(TemporalType.DATE)
    private Date bookingDate;

	public Hotel getHotel() {
		return hotel;
	}

	public void setHotel(Hotel hotel) {
		this.hotel = hotel;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}
	
    public TravelAgentBooking getTravelAgentBooking() {
		return travelAgentBooking;
	}

	public void setTravelAgentBooking(TravelAgentBooking travelAgentBooking) {
		this.travelAgentBooking = travelAgentBooking;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public Long getHotelId() {
		return hotelId;
	}

	public void setHotelId(Long hotelId) {
		this.hotelId = hotelId;
	}

	public Date getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(Date bookingDate) {
		this.bookingDate = bookingDate;
	}
	
	@Override
	public String toString() {
    	return "Id: " + this.getId() + 
    			";Customer Id: " + this.getCustomerId() + 
    			";Hotel Id: " + this.getHotelId() +
    			";Booking Date: " + this.getBookingDate();
	}

}
