package org.apache.roller.weblogger.business.refactored.user;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.User;

/**
 * Service for managing users (CRUD operations).
 */
public interface UserService {

    /**
     * Create a new user.
     * @param user The user to create
     * @throws WebloggerException if creation fails
     */
    void createUser(User user) throws WebloggerException;

    /**
     * Update an existing user.
     * @param user The user to update
     * @throws WebloggerException if update fails
     */
    void updateUser(User user) throws WebloggerException;

    /**
     * Delete a user.
     * @param userId The ID of the user to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteUser(String userId) throws WebloggerException;
}