package uk.ac.newcastle.enterprisemiddleware.flight;

import java.util.Objects;


public class FlightAgent {

	private Long id;
	private String firstName;
	private String lastName;
	private String email;
	private String phoneNumber;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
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
        if (!(o instanceof FlightAgent)) return false;
        FlightAgent agent = (FlightAgent) o;
        return firstName.equals(agent.firstName)  &&
        		lastName.equals(agent.lastName)  &&
        		email.equals(agent.email) &&
        		phoneNumber.equals(agent.phoneNumber);
    }
	
    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, email, phoneNumber);
    }
}
