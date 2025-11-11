package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.io.Serializable;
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
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;

@Entity
@NamedQueries({
	@NamedQuery(name = TravelAgentBooking.FIND_BY_CUSTOMERID, query = "SELECT c FROM TravelAgentBooking c WHERE c.customerId = :customerId"),
	@NamedQuery(name = TravelAgentBooking.FIND_ALL, query = "SELECT c FROM TravelAgentBooking c"),
})
@Table(name = "travelAgentBooking")
public class TravelAgentBooking implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public static final String FIND_BY_CUSTOMERID = "TravelAgentBooking.findAllByCustomerId";
	public static final String FIND_ALL = "TravelAgentBooking.findAll";

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "customer_id", insertable=false, updatable=false)
    @JsonIgnore
    private Customer customer;
    
    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "hotel_id", referencedColumnName="id", insertable=false, updatable=false)
    @JsonIgnore
    private Booking hotelBooking;
	
    @Id
    @SequenceGenerator(name = "travelagent_seq", sequenceName = "travelagent_seq", initialValue = 1, allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator="travelagent_seq")
    private Long id;
    
    @NotNull
    @Column(name = "customer_id")
    private Long customerId;
    
    @NotNull
    @Column(name = "hotel_id")
    private Long hotelId;
    
    @NotNull
    @Column(name = "flight_id")
    private Long flightId;
    
    @NotNull
    @Column(name = "taxi_id")
    private Long taxiId;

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

	public Long getFlightId() {
		return flightId;
	}

	public void setFlightId(Long flightId) {
		this.flightId = flightId;
	}

	public Long getTaxiId() {
		return taxiId;
	}

	public void setTaxiId(Long taxiId) {
		this.taxiId = taxiId;
	}
	
	@Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TravelAgentBooking)) return false;
        TravelAgentBooking booking = (TravelAgentBooking) o;
        return id.equals(booking.id)  &&
        		customerId.equals(booking.customerId)  &&
        		hotelId.equals(booking.hotelId)  &&
        		flightId.equals(booking.flightId) &&
        		taxiId.equals(booking.taxiId);
    }
	
    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, hotelId, flightId, taxiId);
    }
	
	@Override
	public String toString() {
		return "id: " + this.getCustomerId() + 
				";customer id: " + this.getCustomerId() + 
				";flight id: " + this.getFlightId() + 
				";hotel id: " + this.getHotelId() + 
				";taxi id: " + this.getTaxiId();
	}
}
