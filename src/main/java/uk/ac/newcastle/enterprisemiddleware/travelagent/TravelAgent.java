package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.util.Date;


public class TravelAgent {
	
	private Long customerId;

	private Long hotelId;
	private Date hotelDate;

	private Long flightId;
	private Date flightDate;

	private Long taxiId;
	private Date taxiDate;
	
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
	public Date getHotelDate() {
		return hotelDate;
	}
	public void setHotelDate(Date hotelDate) {
		this.hotelDate = hotelDate;
	}
	public Long getFlightId() {
		return flightId;
	}
	public void setFlightId(Long flightId) {
		this.flightId = flightId;
	}
	public Date getFlightDate() {
		return flightDate;
	}
	public void setFlightDate(Date flightDate) {
		this.flightDate = flightDate;
	}
	public Long getTaxiId() {
		return taxiId;
	}
	public void setTaxiId(Long taxiId) {
		this.taxiId = taxiId;
	}
	public Date getTaxiDate() {
		return taxiDate;
	}
	public void setTaxiDate(Date taxiDate) {
		this.taxiDate = taxiDate;
	}
	
}
