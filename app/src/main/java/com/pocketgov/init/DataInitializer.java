package com.pocketgov.init;

import android.util.Log;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.util.IdCardNumberGenerator;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility class for initializing and generating test data for the application.
 * This class manages the creation of interconnected user data, passport data, and tax data.
 *
 * @author Zerun Li @u8014096
 */
public class DataInitializer {
    // Define UUIDs for data collections
    private static final UUID AUTH_USER_LIST_UUID = IdGenerator.generateNameBasedUuid("auth_user_collection");
    private static final UUID PASSPORT_LIST_UUID = IdGenerator.generateNameBasedUuid("user_passport_collection");
    private static final UUID TAX_LIST_UUID = IdGenerator.generateNameBasedUuid("user_tax_collection");
    
    // Define types for data collections
    private static final Type AUTH_USER_LIST_TYPE = new TypeToken<List<User>>() {}.getType();
    private static final Type PASSPORT_LIST_TYPE = new TypeToken<List<PassportInfo>>() {}.getType();
    private static final Type TAX_LIST_TYPE = new TypeToken<List<TaxInfo>>() {}.getType();
    
    // Number of records to generate
    private static final int NUMBER_OF_RECORDS = 2500;
    
    // Flag to force re-initialization
    private static final boolean FORCE_REINITIALIZE = false;
    
    // Formatter for dates in passport info
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd
    
    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private DataInitializer() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Initializes all application test data.
     * 
     * @param storageContract The storage contract implementation to use for data operations
     * @return true if initialization was successful, false otherwise
     */
    public static boolean initializeAllData(StorageContract storageContract) {
        if (FORCE_REINITIALIZE) {
            Log.d("DataInitializer", "FORCE_REINITIALIZE is true. Proceeding directly to data generation and writing.");
        } else {
            // Check if data already exists with expected size
            boolean userDataExists = checkDataExists(storageContract, AUTH_USER_LIST_UUID, AUTH_USER_LIST_TYPE, NUMBER_OF_RECORDS);
            boolean passportDataExists = checkDataExists(storageContract, PASSPORT_LIST_UUID, PASSPORT_LIST_TYPE, NUMBER_OF_RECORDS);
            boolean taxDataExists = checkDataExists(storageContract, TAX_LIST_UUID, TAX_LIST_TYPE, NUMBER_OF_RECORDS);
            
            if (userDataExists && passportDataExists && taxDataExists) {
                Log.d("DataInitializer", "Test data with expected size already exists. Skipping initialization.");
                return true;
            }
        }
        
        // Generate data bundles (containing shared information for User, PassportInfo, and TaxInfo)
        Log.d("DataInitializer", "Generating unified test data...");
        List<UserDataBundle> userDataBundles = createInitialUserDataBundles();
        
        // Convert to User objects and store
        boolean usersInitialized = initializeUserData(storageContract, userDataBundles);
        
        // Convert to PassportInfo objects and store
        boolean passportsInitialized = initializePassportData(storageContract, userDataBundles);
        
        // Convert to TaxInfo objects and store
        boolean taxInfoInitialized = initializeTaxData(storageContract, userDataBundles);
        
        return usersInitialized && passportsInitialized && taxInfoInitialized;
    }
    
    /**
     * Checks if data already exists with the expected size.
     * 
     * @param storageContract The storage contract implementation
     * @param uuid UUID of the data collection
     * @param type Type of the data collection
     * @param expectedSize Expected size of the data collection
     * @return true if data exists with expected size, false otherwise
     */
    private static <T> boolean checkDataExists(StorageContract storageContract, UUID uuid, Type type, int expectedSize) {
        StorageRequest<T> readRequest = new StorageRequest.Builder<T>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(uuid)
                .classType(type)
                .build();
        
        try {
            StorageResponse<T> readResponse = storageContract.executeRequest(readRequest);
            if (readResponse.isSuccess() && readResponse.getData() != null) {
                if (readResponse.getData() instanceof List) {
                    // Data exists and is a list, consider it existing regardless of size
                    Log.d("DataInitializer", "Data exists for UUID: " + uuid + ", skipping re-initialization.");
                    return true;
                }
            } else {
                Log.d("DataInitializer", "No existing data found for UUID: " + uuid);
            }
        } catch (Exception e) {
            Log.e("DataInitializer", "Exception occurred while checking existing data for UUID: " + uuid + ". Error: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Creates initial user data bundles containing shared information for User, PassportInfo, and TaxInfo objects.
     * 
     * @return A list of UserDataBundle objects
     */
    private static List<UserDataBundle> createInitialUserDataBundles() {
        List<UserDataBundle> bundles = new ArrayList<>();
        // Use fixed seed for reproducible random results
        Random random = new Random(7L);  // Fixed seed value
        
        // First, create the four test users
        // 1. comp2100 user
        UserDataBundle user1 = new UserDataBundle(
            "comp2100@anu.edu.au",
            "comp2100",
            "COMP2100 Student",
            "Chihaya",
            "Anon",
            UserIdentity.CITIZEN,
            IdGenerator.generateNameBasedUuid("comp2100@anu.edu.au_avatar"),
            IdCardNumberGenerator.generateSpecificIdCard("110105", LocalDate.of(1999, 9, 8), 1),
            IdCardNumberGenerator.getBirthDate(IdCardNumberGenerator.generateSpecificIdCard("110105", LocalDate.of(1999, 9, 8), 1)),
            "CHN"
        );
        // Add tax info for test user 1
        generateTaxInfoForUser(user1, 3, random);
        bundles.add(user1);
        
        // 2. comp6442 user
        UserDataBundle user2 = new UserDataBundle(
            "comp6442@anu.edu.au",
            "comp6442",
            "COMP6442 Student",
            "Bernardo",
            "Pereira Nunes",
            UserIdentity.GOVERNMENT_EMPLOYEE,
            IdGenerator.generateNameBasedUuid("comp6442@anu.edu.au_avatar"),
            IdCardNumberGenerator.generateSpecificIdCard("110105", LocalDate.of(1982, 11, 18), 1),
            IdCardNumberGenerator.getBirthDate(IdCardNumberGenerator.generateSpecificIdCard("110105", LocalDate.of(1982, 11, 18), 1)),
            "BRA"
        );
        // Add tax info for test user 2
        generateTaxInfoForUser(user2, 3, random);
        bundles.add(user2);
        
        // 3. gov user
        UserDataBundle user3 = new UserDataBundle(
            "gov",
            "gov",
            "Admin User",
            "Admin",
            "User",
            UserIdentity.GOVERNMENT_EMPLOYEE,
            IdGenerator.generateNameBasedUuid("gov_avatar"),
            IdCardNumberGenerator.generateSpecificIdCard("610404", LocalDate.of(1971, 3, 7), 1),
            IdCardNumberGenerator.getBirthDate(IdCardNumberGenerator.generateSpecificIdCard("610404", LocalDate.of(1971, 3, 7), 1)),
            "CHN"
        );
        // Add tax info for test user 3
        generateTaxInfoForUser(user3, 3, random);
        bundles.add(user3);
        
        // 4. citizen user
        UserDataBundle user4 = new UserDataBundle(
            "citizen",
            "citizen",
            "Citizen User",
            "Citizen",
            "User",
            UserIdentity.CITIZEN,
            IdGenerator.generateNameBasedUuid("citizen_avatar"),
            IdCardNumberGenerator.generateSpecificIdCard("110226", LocalDate.of(1970, 12, 27), 1),
            IdCardNumberGenerator.getBirthDate(IdCardNumberGenerator.generateSpecificIdCard("110226", LocalDate.of(1970, 12, 27), 1)),
            "CHN"
        );
        // Add tax info for test user 4
        generateTaxInfoForUser(user4, 3, random);
        bundles.add(user4);
        
        // Data for random users
        String[] domains = {"example.com", "test.org", "sample.net", "domain.io"};
        String[] firstNames = {"Oliver", "Liam", "Emma", "Noah", "Ava", "Elijah", "Charlotte", "William", "Sophia", "James", 
                               "Amelia", "Benjamin", "Isabella", "Lucas", "Mia", "Henry", "Evelyn", "Alexander", "Harper", "Michael", 
                               "Elizabeth", "Daniel", "Emily", "Matthew", "Sofia", "Joseph", "Abigail", "Sebastian", "Ella", "David"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez", 
                             "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas", "Taylor", "Moore", "Jackson", "Martin", 
                             "Lee", "Perez", "Thompson", "White", "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson"};
        String[] nationalities = {"USA", "CAN", "AUS", "GBR", "NZL", "DEU", "FRA", "JPN", "CHN", "IND", "BRA", "MEX", "ZAF", "ESP", "ITA"};
        
        // Generate random users
        int remainingCount = NUMBER_OF_RECORDS - bundles.size();
        
        for (int i = 0; i < remainingCount; i++) {
            UserDataBundle bundle = new UserDataBundle();
            bundle.setFirstName(firstNames[random.nextInt(firstNames.length)]);
            bundle.setLastName(lastNames[random.nextInt(lastNames.length)]);
            
            // Generate email
            String emailBase = (bundle.getFirstName().toLowerCase() + "." + bundle.getLastName().toLowerCase() + random.nextInt(1000));
            bundle.setEmail(emailBase + "@" + domains[random.nextInt(domains.length)]);
            bundle.setPassword("password" + random.nextInt(10000));
            bundle.setNickname(bundle.getFirstName() + " " + bundle.getLastName().charAt(0) + ".");
            
            // Generate avatar
            String avatarName = bundle.getEmail() + "_avatar";
            bundle.setPhotoUuid(IdGenerator.generateNameBasedUuid(avatarName));
            
            // Randomly assign identity
            bundle.setIdentity((random.nextInt(10) == 0) ? UserIdentity.GOVERNMENT_EMPLOYEE : UserIdentity.CITIZEN);
            
            // Generate personal identity number and extract birth date
            String personalIdentityNumber = IdCardNumberGenerator.generateRandomTestIdCard();
            bundle.setPersonalIdentityNumber(personalIdentityNumber);
            bundle.setBirthDate(IdCardNumberGenerator.getBirthDate(personalIdentityNumber));
            
            // Assign nationality
            bundle.setNationality(nationalities[random.nextInt(nationalities.length)]);
            
            // Generate tax info for this user (1-3 records)
            int numTaxRecords = random.nextInt(3) + 1; // 1-3 records
            generateTaxInfoForUser(bundle, numTaxRecords, random);
            
            bundles.add(bundle);
        }
        
        return bundles;
    }

    /**
     * Generates tax information for a user.
     * 
     * @param userBundle The user data bundle to add tax information to
     * @param numRecords The number of tax records to generate
     * @param random The random number generator to use
     */
    private static void generateTaxInfoForUser(UserDataBundle userBundle, int numRecords, Random random) {
        int currentYear = Year.now().getValue();
        
        for (int i = 0; i < numRecords; i++) {
            // Generate a tax year between 2018 and current year
            String taxYear = String.valueOf(random.nextInt(currentYear - 2018 + 1) + 2018);
            
            // Generate random income and deduction
            double income = 20000 + random.nextDouble() * 80000; // Income between 20,000 and 100,000
            double deduction = income * (0.05 + random.nextDouble() * 0.15); // Deduction between 5% and 20% of income
            
            // Generate unique tax record ID
            UUID recordId = UUID.randomUUID();
            
            // Occasionally attach a file (for 30% of records)
            UUID attachedFile = random.nextDouble() < 0.3 ? UUID.randomUUID() : null;
            
            // Create tax info with the user's name and ID
            TaxInfo taxInfo = new TaxInfo(
                    recordId,
                    userBundle.getPersonalIdentityNumber(),
                    userBundle.getFirstName() + " " + userBundle.getLastName(),
                    "TP" + userBundle.getPersonalIdentityNumber().substring(userBundle.getPersonalIdentityNumber().length() - 5),
                    income,
                    deduction,
                    attachedFile,
                    taxYear
            );
            
            userBundle.addTaxInfo(taxInfo);
        }
    }

    /**
     * Creates one user data bundle containing shared information for User objects.
     * 
     * @return A UserDataBundle object
     */
    public static UserDataBundle createUserData() {
        UserDataBundle bundle = new UserDataBundle();
        // Use fixed seed for reproducible random results
        Random random = new Random(7L);  // Fixed seed value
        
        // Data for random users
        String[] domains = {"example.com", "test.org", "sample.net", "domain.io"};
        String[] firstNames = {"Oliver", "Liam", "Emma", "Noah", "Ava", "Elijah", "Charlotte", "William", "Sophia", "James", 
                               "Amelia", "Benjamin", "Isabella", "Lucas", "Mia", "Henry", "Evelyn", "Alexander", "Harper", "Michael", 
                               "Elizabeth", "Daniel", "Emily", "Matthew", "Sofia", "Joseph", "Abigail", "Sebastian", "Ella", "David"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez", 
                             "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas", "Taylor", "Moore", "Jackson", "Martin", 
                             "Lee", "Perez", "Thompson", "White", "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson"};
        String[] nationalities = {"USA", "CAN", "AUS", "GBR", "NZL", "DEU", "FRA", "JPN", "CHN", "IND", "BRA", "MEX", "ZAF", "ESP", "ITA"};

        bundle.setFirstName(firstNames[random.nextInt(firstNames.length)]);
        bundle.setLastName(lastNames[random.nextInt(lastNames.length)]);
        
        // Generate email
        String emailBase = (bundle.getFirstName().toLowerCase() + "." + bundle.getLastName().toLowerCase() + random.nextInt(1000));
        bundle.setEmail(emailBase + "@" + domains[random.nextInt(domains.length)]);
        bundle.setPassword("password" + random.nextInt(10000));
        bundle.setNickname(bundle.getFirstName() + " " + bundle.getLastName().charAt(0) + ".");
        
        // Generate avatar
        String avatarName = bundle.getEmail() + "_avatar";
        bundle.setPhotoUuid(IdGenerator.generateNameBasedUuid(avatarName));
        
        // Randomly assign identity
        bundle.setIdentity((random.nextInt(10) == 0) ? UserIdentity.GOVERNMENT_EMPLOYEE : UserIdentity.CITIZEN);
        
        // Generate personal identity number and extract birth date
        String personalIdentityNumber = IdCardNumberGenerator.generateRandomTestIdCard();
        bundle.setPersonalIdentityNumber(personalIdentityNumber);
        bundle.setBirthDate(IdCardNumberGenerator.getBirthDate(personalIdentityNumber));
        
        // Assign nationality
        bundle.setNationality(nationalities[random.nextInt(nationalities.length)]);
        
        // Generate tax info for this user (1-3 records)
        int numTaxRecords = random.nextInt(3) + 1; // 1-3 records
        generateTaxInfoForUser(bundle, numTaxRecords, random);
        
        return bundle;
    }
    
    /**
     * Initializes user data in storage.
     * 
     * @param storageContract The storage contract implementation
     * @param userDataBundles List of user data bundles
     * @return true if initialization was successful, false otherwise
     */
    private static boolean initializeUserData(StorageContract storageContract, List<UserDataBundle> userDataBundles) {
        List<User> users = new ArrayList<>();
        
        // Convert data bundles to User objects
        for (UserDataBundle bundle : userDataBundles) {
            Credential credentials = Credential.createWithPlainTextPassword(bundle.getEmail(), bundle.getPassword());
            User user = new User(
                    bundle.getPersonalIdentityNumber(),
                    credentials,
                    bundle.getNickname(),
                    bundle.getPhotoUuid(),
                    bundle.getIdentity(),
                    bundle.getFirstName(),
                    bundle.getLastName()
            );
            users.add(user);
        }
        
        // Write users to storage
        StorageRequest<List<User>> writeRequest = new StorageRequest.Builder<List<User>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(AUTH_USER_LIST_UUID)
                .data(users)
                .structuredWriteType(FileType.XML) // Using XML format for user data
                .build();
        
        try {
            StorageResponse<List<User>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                Log.e("DataInitializer", "Failed to initialize user data: " + writeResponse.getMessage());
                return false;
            }
            Log.d("DataInitializer", "Successfully wrote " + users.size() + " users to storage with UUID: " + AUTH_USER_LIST_UUID);
            return true;
        } catch (Exception e) {
            Log.e("DataInitializer", "Exception occurred during user data initialization write: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Initializes passport data in storage.
     * 
     * @param storageContract The storage contract implementation
     * @param userDataBundles List of user data bundles
     * @return true if initialization was successful, false otherwise
     */
    private static boolean initializePassportData(StorageContract storageContract, List<UserDataBundle> userDataBundles) {
        List<PassportInfo> passports = new ArrayList<>();
        Random random = new Random();
        
        // Convert data bundles to PassportInfo objects
        for (UserDataBundle bundle : userDataBundles) {
            // Generate random passport number
            String passportNumber = "P" + String.format("%08d", random.nextInt(100000000));
            
            // Generate issue and expiry dates
            LocalDate birthDate = bundle.getBirthDate();
            
            // Issue date is after 18th birthday but before today
            long minDayIssue = birthDate.plusYears(18).toEpochDay();
            long maxDayIssue = LocalDate.now().minusDays(1).toEpochDay();
            long randomDayIssue = ThreadLocalRandom.current().nextLong(minDayIssue, maxDayIssue + 1);
            LocalDate issueDate = LocalDate.ofEpochDay(randomDayIssue);
            
            // Expiry date is 10 years after issue date
            LocalDate expiryDate = issueDate.plusYears(10);
            
            PassportInfo passport = new PassportInfo(
                    bundle.getPersonalIdentityNumber(),
                    bundle.getFirstName(),
                    bundle.getLastName(),
                    passportNumber,
                    bundle.getNationality(),
                    birthDate.format(DATE_FORMATTER),
                    issueDate.format(DATE_FORMATTER),
                    expiryDate.format(DATE_FORMATTER)
            );
            
            passports.add(passport);
        }
        
        // Write passports to storage
        StorageRequest<List<PassportInfo>> writeRequest = new StorageRequest.Builder<List<PassportInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(PASSPORT_LIST_UUID)
                .data(passports)
                .structuredWriteType(FileType.JSON) // Using JSON format for passport data
                .build();
        
        try {
            StorageResponse<List<PassportInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                Log.e("DataInitializer", "Failed to initialize passport data: " + writeResponse.getMessage());
                return false;
            }
            Log.d("DataInitializer", "Successfully wrote " + passports.size() + " passports to storage with UUID: " + PASSPORT_LIST_UUID);
            return true;
        } catch (Exception e) {
            Log.e("DataInitializer", "Exception occurred during passport data initialization write: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Initializes tax data in storage.
     * 
     * @param storageContract The storage contract implementation
     * @param userDataBundles List of user data bundles
     * @return true if initialization was successful, false otherwise
     */
    private static boolean initializeTaxData(StorageContract storageContract, List<UserDataBundle> userDataBundles) {
        List<TaxInfo> allTaxInfo = new ArrayList<>();
        
        // Collect all tax info from user data bundles
        for (UserDataBundle bundle : userDataBundles) {
            allTaxInfo.addAll(bundle.getTaxInfos());
        }
        
        // Write tax info to storage
        StorageRequest<List<TaxInfo>> writeRequest = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_LIST_UUID)
                .data(allTaxInfo)
                .structuredWriteType(FileType.JSON) // Using JSON format for tax data
                .build();
        
        try {
            StorageResponse<List<TaxInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                Log.e("DataInitializer", "Failed to initialize tax data: " + writeResponse.getMessage());
                return false;
            }
            Log.d("DataInitializer", "Successfully wrote " + allTaxInfo.size() + " tax records to storage with UUID: " + TAX_LIST_UUID);
            return true;
        } catch (Exception e) {
            Log.e("DataInitializer", "Exception occurred during tax data initialization write: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
