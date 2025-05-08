package com.pocketgov.passport.util;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility class for initializing passport test data.
 * 
 * @author Zerun Li
 */
public class PassportTestDataUtil {

    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();
    private static final int NUMBER_OF_PASSPORTS = 2500;
    
    /**
     * Flag to force re-initialization of test data, regardless of existing data.
     */
    private static final boolean FORCE_REINITIALIZE = false; // Set to true to always overwrite

    // Private constructor to prevent instantiation
    private PassportTestDataUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes the storage with sample passport data.
     * Checks FORCE_REINITIALIZE flag first. If false, attempts to read existing data.
     * If data exists and is not empty, skips initialization.
     * Otherwise (or if FORCE_REINITIALIZE is true), generates and writes new data.
     *
     * @param storageContract The storage contract implementation to use.
     * @return true if initialization was successful or skipped appropriately, false otherwise.
     */
    public static boolean initializeTestData(StorageContract storageContract) {
        // 1. Check the force reinitialize flag
        if (FORCE_REINITIALIZE) {
            System.out.println("FORCE_REINITIALIZE is true. Proceeding directly to data generation and writing for UUID: " + PASSPORT_LIST_UUID);
        } else {
            // 2. Attempt to read existing data first (only if not forcing reinitialization)
            StorageRequest<List<PassportInfo>> readRequest = new StorageRequest.Builder<List<PassportInfo>>()
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(PASSPORT_LIST_UUID)
                    .classType(PASSPORT_LIST_TYPE)
                    .build();

            try {
                StorageResponse<List<PassportInfo>> readResponse = storageContract.executeRequest(readRequest);
                // If data exists and has the expected number of passports, no need to initialize
                if (readResponse.isSuccess() && readResponse.getData() != null && readResponse.getData().size() == NUMBER_OF_PASSPORTS) {
                    System.out.println("Passport test data with expected size (" + NUMBER_OF_PASSPORTS + ") already exists for UUID: " + PASSPORT_LIST_UUID + ". Skipping initialization.");
                    return true;
                } else if (readResponse.isSuccess() && readResponse.getData() != null) {
                    // Log if data exists but size is wrong, then proceed to overwrite
                    System.out.println("Passport test data exists for UUID: " + PASSPORT_LIST_UUID + " but size (" + readResponse.getData().size() + ") does not match expected (" + NUMBER_OF_PASSPORTS + "). Proceeding with initialization.");
                } else if (readResponse.isSuccess() && readResponse.getData() == null) {
                    // Log if read was successful but data is null (e.g., file not found)
                    System.out.println("No existing passport test data found for UUID: " + PASSPORT_LIST_UUID + ". Proceeding with initialization.");
                }
                // If read failed, proceed to write (handled implicitly by falling through)
            } catch (Exception e) {
                // Log read error but proceed to write, as the goal is to ensure data exists
                System.err.println("Exception occurred while checking existing passport test data for UUID: " + PASSPORT_LIST_UUID + ". Proceeding with initialization. Error: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // 3. Generate and write new data (if forced or if read check indicated need)
        System.out.println("Initializing/Overwriting passport test data for UUID: " + PASSPORT_LIST_UUID);
        List<PassportInfo> samplePassports = createSamplePassportList();

        StorageRequest<List<PassportInfo>> writeRequest = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(samplePassports)
                .structuredWriteType(FileType.JSON)
                .build();

        try {
            StorageResponse<List<PassportInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                System.err.println("Failed to initialize passport test data: " + writeResponse.getMessage());
            } else {
                System.out.println("Successfully wrote/overwrote " + samplePassports.size() + " passports (intended: " + NUMBER_OF_PASSPORTS + ") to storage with UUID: " + PASSPORT_LIST_UUID);
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            System.err.println("Exception occurred during passport test data initialization write for UUID: " + PASSPORT_LIST_UUID);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Creates a list of sample PassportInfo objects.
     *
     * @return A list containing 2500 randomly generated passport data entries.
     */
    private static List<PassportInfo> createSamplePassportList() {
        List<PassportInfo> passports = new ArrayList<>();
        Random random = new Random();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

        String[] firstNames = {"Olivia", "Liam", "Emma", "Noah", "Ava", "Oliver", "Sophia", "Elijah", "Isabella", "Mateo", "Mia", "Lucas", "Charlotte", "Levi", "Amelia"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson"};
        String[] nationalities = {"USA", "CAN", "GBR", "AUS", "NZL", "DEU", "FRA", "JPN", "CHN", "IND"};

        int targetSize = NUMBER_OF_PASSPORTS;

        for (int i = 0; i < targetSize; i++) {
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            String nationality = nationalities[random.nextInt(nationalities.length)];

            // Generate random passport number (e.g., P + 8 digits)
            String passportNumber = "P" + String.format("%08d", random.nextInt(100000000));

            // Generate random dates
            long minDayBirth = LocalDate.of(1950, 1, 1).toEpochDay();
            long maxDayBirth = LocalDate.of(2005, 12, 31).toEpochDay();
            long randomDayBirth = ThreadLocalRandom.current().nextLong(minDayBirth, maxDayBirth + 1);
            LocalDate dateOfBirth = LocalDate.ofEpochDay(randomDayBirth);

            long minDayIssue = dateOfBirth.plusYears(18).toEpochDay(); // Assume issued after 18th birthday
            long maxDayIssue = LocalDate.now().minusDays(1).toEpochDay(); // Issued before today
            // Ensure issue date is not before birth date + 18 years
            long actualMinDayIssue = Math.max(minDayIssue, dateOfBirth.plusYears(18).toEpochDay());
            long randomDayIssue = ThreadLocalRandom.current().nextLong(actualMinDayIssue, maxDayIssue + 1);
            LocalDate issueDate = LocalDate.ofEpochDay(randomDayIssue);

            // Assume passport validity of 10 years
            LocalDate expiryDate = issueDate.plusYears(10);

            passports.add(new PassportInfo(
                    firstName,
                    lastName,
                    passportNumber,
                    nationality,
                    dateOfBirth.format(dateFormatter),
                    issueDate.format(dateFormatter),
                    expiryDate.format(dateFormatter)
            ));
        }

        return passports;
    }
}