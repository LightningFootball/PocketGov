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

    // Reuse the same UUID and Type as in PassportServiceImpl for consistency
    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();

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
        List<PassportInfo> samplePassports = createSamplePassportList();

        StorageRequest<List<PassportInfo>> request = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(samplePassports)
                .build();

        try {
            StorageResponse<List<PassportInfo>> response = storageContract.executeRequest(request);
            if (!response.isSuccess()) {
                System.err.println("Failed to initialize passport test data: " + response.getMessage());
            }
            return response.isSuccess();
        } catch (Exception e) {
            System.err.println("Exception occurred while initializing passport test data for UUID: " + PASSPORT_LIST_UUID);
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

        int targetSize = 2500;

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