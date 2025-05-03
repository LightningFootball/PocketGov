package com.pocketgov.passport.util;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.passport.model.PassportInfo;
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

    // Private constructor to prevent instantiation
    private PassportTestDataUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes the storage with sample passport data.
     * This will overwrite any existing data associated with PASSPORT_LIST_UUID.
     *
     * @param storageContract The storage contract implementation to use.
     * @return true if initialization was successful, false otherwise.
     */
    public static boolean initializeTestData(StorageContract storageContract) {
        // 1. Attempt to read existing data first
        StorageRequest<List<PassportInfo>> readRequest = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .classType(PASSPORT_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<PassportInfo>> readResponse = storageContract.executeRequest(readRequest);
            // If data exists and is not empty, no need to initialize
            if (readResponse.isSuccess() && readResponse.getData() != null && !readResponse.getData().isEmpty()) {
                System.out.println("Passport test data already exists for UUID: " + PASSPORT_LIST_UUID + ". Skipping initialization.");
                return true;
            }
        } catch (Exception e) {
            // Log read error but proceed to write, as the goal is to ensure data exists
            System.err.println("Exception occurred while checking existing passport test data for UUID: " + PASSPORT_LIST_UUID + ". Proceeding with initialization.");
            // e.printStackTrace(); // Optional: uncomment for detailed debugging
        }

        // 2. If read failed or data is empty, generate and write new data
        System.out.println("Initializing passport test data for UUID: " + PASSPORT_LIST_UUID);
        List<PassportInfo> samplePassports = createSamplePassportList();

        StorageRequest<List<PassportInfo>> writeRequest = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(samplePassports)
                .build();

        try {
            StorageResponse<List<PassportInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                System.err.println("Failed to initialize passport test data: " + writeResponse.getMessage());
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