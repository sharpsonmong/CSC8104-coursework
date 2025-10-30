package uk.ac.newcastle.enterprisemiddleware.booking;

import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;


/**
 * <p>This is a Repository class and connects the Service/Control layer (see {@link BookingService} with the
 * Domain/Entity Object (see {@link Booking}).<p/>
 */
@RequestScoped
public class BookingRepository {
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    EntityManager em;
    
    /**
     * <p>Returns a single Booking object, specified by a Long id.<p/>
     *
     * @param id The id field of the Booking to be returned
     * @return The Booking with the specified id
     */
    Booking findById(Long id) {
        return em.find(Booking.class, id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link Booking} objects, sorted alphabetically by name.</p>
     *
     * @return List of Booking objects
     */
    List<Booking> findAllOrderedByDate() {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_ALL, Booking.class);
        return query.getResultList();
    }
    
    /**
     * <p>Returns a List of all persisted {@link Booking} objects by customer id, sorted alphabetically by name.</p>
     *
     * @return List of Booking objects
     */
    List<Booking> findAllByCustomerId(Long id) {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_BY_CUSTOMERID, Booking.class).setParameter("customerId", id);
        return query.getResultList();
    }
    
    /**
     * <p>Returns a single Booking object, specified by id and booking date.</p>
     *
     * <p>If there is more than one Booking with the specified id and booking date, only the first encountered will be returned.<p/>
     *
     * @param email The email field of the Booking to be returned
     * @return The first Booking with the specified email
     */
    Booking findByHotelIdAndBookingDate(Long hotelId, Date bookingDate) {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_BY_HOTELID_AND_BOOKINGDATE, Booking.class).
        		setParameter("hotelId", hotelId).
        		setParameter("bookingDate", bookingDate);
        return query.getSingleResult();
    }
    
    /**
     * <p>Persists the provided Booking object to the application database using the EntityManager.</p>
     *
     * <p>{@link javax.persistence.EntityManager#persist(Object) persist(Object)} takes an entity instance, adds it to the
     * context and makes that instance managed (ie future updates to the entity will be tracked)</p>
     *
     * <p>persist(Object) will set the @GeneratedValue @Id for an object.</p>
     *
     * @param contact The Booking object to be persisted
     * @return The Booking object that has been persisted
     * @throws ConstraintViolationException, ValidationException, Exception
     */
    Booking create(Booking booking) throws Exception {
    	log.info("BookingRespository.create() - Creating Hotel ID: " + booking.getHotelId() + "Date: "+ booking.getBookingDate());
    	
    	em.persist(booking);
    	
    	return booking;
    }
    
    /**
     * <p>Deletes the provided Booking object from the application database if found there</p>
     *
     * @param booking The Booking object to be removed from the application database
     * @return The Booking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    Booking delete(Booking booking) throws Exception {
        log.info("BookingRepository.delete() - Deleting " + booking.getHotelId() + " " + booking.getBookingDate());

        if (booking.getId() != null) {
            /*
             * The Hibernate session (aka EntityManager's persistent context) is closed and invalidated after the commit(),
             * because it is bound to a transaction. The object goes into a detached status. If you open a new persistent
             * context, the object isn't known as in a persistent state in this new context, so you have to merge it.
             *
             * Merge sees that the object has a primary key (id), so it knows it is not new and must hit the database
             * to reattach it.
             *
             * Note, there is NO remove method which would just take a primary key (id) and a entity class as argument.
             * You first need an object in a persistent state to be able to delete it.
             *
             * Therefore we merge first and then we can remove it.
             */
            em.remove(em.merge(booking));

        } else {
            log.info("BookingRepository.delete() - No ID was found so can't Delete.");
        }

        return booking;
    }
}
