package com.pocketgov.passport.service;

import com.pocketgov.passport.model.PassportInfo;

import java.util.List;
import java.util.Optional;

/**
 * Interface defining operations for managing Passport information.
 * 
 * @author Zerun Li
 */
public interface PassportService {

    /**
     * Retrieves all passport information records.
     *
     * @return A list of all PassportInfo objects, or an empty list if none are found.
     */
    List<PassportInfo> getAllPassports();

    /**
     * Updates passport information. Merges the provided list with the existing data.
     * If a passport with the same identifier already exists, it will be overwritten by the one in the input list.
     *
     * @param passportsToUpdate A list of PassportInfo objects to add or update.
     * @return true if the update operation was successful, false otherwise.
     */
    boolean updatePassports(List<PassportInfo> passportsToUpdate);

    /**
     * Deletes a specific passport information record.
     *
     * @param passportToDelete The PassportInfo object to delete (matching is based on the identifier, e.g., passport number).
     * @return true if the deletion was successful (or if the passport didn't exist), false otherwise.
     */
    boolean deletePassport(PassportInfo passportToDelete);

    // Potentially add methods for saving the entire list (overwriting)
    // boolean saveAllPassports(List<PassportInfo> passports);
}