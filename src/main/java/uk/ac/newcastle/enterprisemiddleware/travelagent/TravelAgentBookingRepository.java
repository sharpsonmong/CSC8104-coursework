package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;


/**
 * <p>This is a Repository class and connects the Service/Control layer (see {@link TravelAgentBookingService} with the
 * Domain/Entity Object (see {@link TravelAgentBooking}).<p/>
 */
@RequestScoped
public class TravelAgentBookingRepository {
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    EntityManager em;
    
    /**
     * <p>Returns a List of all persisted {@link TravelAgentBooking} objects.</p>
     *
     * @return List of TravelAgentBooking objects
     */
    List<TravelAgentBooking> findAll() {
        TypedQuery<TravelAgentBooking> query = em.createNamedQuery(TravelAgentBooking.FIND_ALL, TravelAgentBooking.class);
        return query.getResultList();
    }
    
    /**
     * <p>Returns a single TravelAgentBooking object, specified by a Long id.<p/>
     *
     * @param id The id field of the TravelAgentBooking to be returned
     * @return The TravelAgentBooking with the specified id
     */
    TravelAgentBooking findById(Long id) {
        return em.find(TravelAgentBooking.class, id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link TravelAgentBooking} objects by customer id</p>
     *
     * @return List of TravelAgentBooking objects
     */
    List<TravelAgentBooking> findAllByCustomerId(Long id) {
        TypedQuery<TravelAgentBooking> query = em.createNamedQuery(TravelAgentBooking.FIND_BY_CUSTOMERID, TravelAgentBooking.class).setParameter("customerId", id);
        return query.getResultList();
    }
    
    /**
     * <p>Persists the provided TravelAgentBooking object to the application database using the EntityManager.</p>
     *
     * <p>{@link javax.persistence.EntityManager#persist(Object) persist(Object)} takes an entity instance, adds it to the
     * context and makes that instance managed (ie future updates to the entity will be tracked)</p>
     *
     * <p>persist(Object) will set the @GeneratedValue @Id for an object.</p>
     *
     * @param contact The TravelAgentBooking object to be persisted
     * @return The TravelAgentBooking object that has been persisted
     * @throws ConstraintViolationException, ValidationException, Exception
     */
    TravelAgentBooking create(TravelAgentBooking travelAgentBooking) throws Exception {
    	log.info("TravelAgentBookingRespository.create() - Creating" + travelAgentBooking.toString());
    	
    	em.persist(travelAgentBooking);
    	
    	return travelAgentBooking;
    }
    
    /**
     * <p>Deletes the provided TravelAgentBooking object from the application database if found there</p>
     *
     * @param travelAgentBooking The TravelAgentBooking object to be removed from the application database
     * @return The TravelAgentBooking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    TravelAgentBooking delete(TravelAgentBooking travelAgentBooking) throws Exception {
        log.info("TravelAgentBookingRepository.delete() - Deleting " + travelAgentBooking.toString());

        if (travelAgentBooking.getId() != null) {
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
            em.remove(em.merge(travelAgentBooking));

        } else {
            log.info("TravelAgentBookingRepository.delete() - No ID was found so can't Delete.");
        }

        return travelAgentBooking;
    }
}
