package uk.ac.newcastle.enterprisemiddleware.hotel;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

/**
 * <p>This is a Repository class and connects the Service/Control layer (see {@link HotelService} with the
 * Domain/Entity Object (see {@link Hotel}).<p/>
 */
@RequestScoped
public class HotelRepository {

	
    @Inject
    @Named("logger")
    Logger log;

    @Inject
    EntityManager em;
    
    /**
     * <p>Returns a single Hotel object, specified by a Long id.<p/>
     *
     * @param id The id field of the Hotel to be returned
     * @return The Hotel with the specified id
     */
    Hotel findById(Long id) {
    	return em.find(Hotel.class, id);
    }

    /**
     * <p>Returns a List of all persisted {@link Hotel} objects, sorted alphabetically by name.</p>
     *
     * @return List of Hotel objects
     */
    List<Hotel> findAllOrderedByName() {
        TypedQuery<Hotel> query = em.createNamedQuery(Hotel.FIND_ALL, Hotel.class);
        return query.getResultList();
    }
    
    /**
     * <p>Returns a single Hotel object, specified by a phone number.</p>
     *
     * <p>If there is more than one Hotel with the specified phone number, only the first encountered will be returned.<p/>
     *
     * @param phoneNumber The email field of the Hotel to be returned
     * @return The first Hotel with the specified phone number
     */
    Hotel findByPhoneNumber(String phoneNumber) {
        TypedQuery<Hotel> query = em.createNamedQuery(Hotel.FIND_BY_EMAIL, Hotel.class).setParameter("phoneNumber", phoneNumber);
        return query.getSingleResult();
    }
    
    /**
     * <p>Persists the provided Hotel object to the application database using the EntityManager.</p>
     *
     * <p>{@link javax.persistence.EntityManager#persist(Object) persist(Object)} takes an entity instance, adds it to the
     * context and makes that instance managed (ie future updates to the entity will be tracked)</p>
     *
     * <p>persist(Object) will set the @GeneratedValue @Id for an object.</p>
     *
     * @param contact The Hotel object to be persisted
     * @return The Hotel object that has been persisted
     * @throws ConstraintViolationException, ValidationException, Exception
     */
    Hotel create(Hotel hotel) throws Exception {
    	log.info("HotelRespository.create() - Creating " + hotel.toString());
    	
    	em.persist(hotel);
    	
    	return hotel;
    }
    
    /**
     * <p>Deletes the provided Hotel object from the application database if found there</p>
     *
     * @param hotel The Hotel object to be removed from the application database
     * @return The Hotel object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    Hotel delete(Hotel hotel) throws Exception {
        log.info("HotelRepository.delete() - Deleting " + hotel.toString());

        if (hotel.getId() != null) {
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
            em.remove(em.merge(hotel));

        } else {
            log.info("HotelRepository.delete() - No ID was found so can't Delete.");
        }

        return hotel;
    }
}
