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
    	log.info("HotelRespository.create() - Creating " + hotel.getName());
    	
    	em.persist(hotel);
    	
    	return hotel;
    }
}
