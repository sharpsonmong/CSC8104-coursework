package uk.ac.newcastle.enterprisemiddleware.hotel;

import java.util.List;
import java.util.logging.Logger;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * <p>This Service assumes the Control responsibility in the ECB pattern.</p>
 *
 * <p>The validation is done here so that it may be used by other Boundary Resources. Other Business Logic would go here
 * as well.</p>
 */
@Dependent
public class HotelService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    HotelValidator validator;
    
    @Inject
    HotelRepository crud;
    
    /**
     * <p>Returns a single Hotel object, specified by a Long id.<p/>
     *
     * @param id The id field of the Hotel to be returned
     * @return The Hotel with the specified id
     */
    public Hotel findById(Long id) {
    	return crud.findById(id);
    }
    
    /**
     * <p>Returns a List of all persisted {@link Hotel} objects, sorted alphabetically by name.<p/>
     *
     * @return List of Hotel objects
     */
    List<Hotel> findAllOrderedByName() {
        return crud.findAllOrderedByName();
    }
    
    /**
     * <p>Writes the provided Hotel object to the application database.<p/>
     *
     * <p>Validates the data in the provided Hotel object using a {@link HotelValidator} object.<p/>
     */
    Hotel create(Hotel hotel) throws Exception {
        log.info("HotelService.create() - Creating " + hotel.getName());

        // Check to make sure the data fits with the parameters in the Hotel model and passes validation.
        validator.validateHotel(hotel);

        return crud.create(hotel);
    }
}
