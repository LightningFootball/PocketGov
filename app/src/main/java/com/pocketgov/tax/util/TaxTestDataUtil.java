package com.pocketgov.tax.util;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.repository.FileType;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.util.IdGenerator;

import java.lang.reflect.Type;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating and managing tax test data.
 * This class is responsible for creating a sample list of tax records and storing them in a
 * structured format.
 *
 * @author Ying Chang @u7905019
 */
public class TaxTestDataUtil {

    private static final UUID TAX_LIST_UUID = IdGenerator.generateNameBasedUuid("user_tax_collection");
    private static final Type TAX_LIST_TYPE = new TypeToken<List<TaxInfo>>() {}.getType();
    private static final int NUMBER_OF_TAXES = 2500;
    private static final boolean FORCE_REINITIALIZE = false;

    private TaxTestDataUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes sample tax data for testing or setup purposes.
     *
     * This method checks if the expected number of tax records already exists in storage.
     * If data is present and reinitialization is not forced (i.e., FORCE_REINITIALIZE is false),
     * the method skips writing and returns true.
     *
     * If the data is missing or forced reinitialization is enabled, it generates a list of sample
     * tax data and writes it to structured storage in JSON format.
     *
     * @param storageContract The storage interface used to perform read/write operations.
     * @return true if the data already exists or is successfully written; false otherwise.
     */
    public static boolean initializeTestData(StorageContract storageContract) {
        if (!FORCE_REINITIALIZE) {
            StorageRequest<List<TaxInfo>> readRequest = new StorageRequest.Builder<List<TaxInfo>>()
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(TAX_LIST_UUID)
                    .classType(TAX_LIST_TYPE)
                    .build();

            try {
                StorageResponse<List<TaxInfo>> readResponse = storageContract.executeRequest(readRequest);
                if (readResponse.isSuccess() && readResponse.getData() != null && readResponse.getData().size() == NUMBER_OF_TAXES) {
                    System.out.println("Tax data already exists. Skipping init.");
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error reading existing tax data: " + e.getMessage());
            }
        }

        List<TaxInfo> sampleData = createSampleTaxList();

        StorageRequest<List<TaxInfo>> writeRequest = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_LIST_UUID)
                .data(sampleData)
                .structuredWriteType(FileType.JSON)
                .build();

        try {
            StorageResponse<List<TaxInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (writeResponse.isSuccess()) {
                System.out.println("Initialized " + sampleData.size() + " tax records.");
            } else {
                System.err.println("Failed to write tax data: " + writeResponse.getMessage());
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            System.err.println("Error writing tax data: " + e.getMessage());
            return false;
        }
    }

    /**
     * Generates a list of sample TaxInfo objects for testing or initialization.
     *
     * This method creates a fixed number (defined by NUMBER_OF_TAXES) of randomly generated
     * tax records. Each record contains:
     * - A randomly selected taxpayer name and ID
     * - Randomized income and deduction values within a realistic range
     * - A unique record ID
     * - An optional attached file (randomly included)
     * - A tax year between 2000 and the current year
     *
     * @return A list of randomly generated TaxInfo objects.
     */
    private static List<TaxInfo> createSampleTaxList() {
        List<TaxInfo> list = new ArrayList<>();
        Random random = new Random();

        String[] taxPayerNames = {"John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah"};
        String[] taxPayerIds = {"TP001", "TP002", "TP003", "TP004", "TP005", "TP006", "TP007", "TP008", "TP009", "TP010"};

        for (int i = 0; i < NUMBER_OF_TAXES; i++) {
            String name = taxPayerNames[random.nextInt(taxPayerNames.length)];
            String id = taxPayerIds[random.nextInt(taxPayerIds.length)];
            double income = 5000 + random.nextDouble() * 45000;
            double deduction = 500 + random.nextDouble() * 9500;
            UUID recordId = UUID.randomUUID();
            UUID attachedFile = random.nextBoolean() ? UUID.randomUUID() : null;
            int currentYear = Year.now().getValue();
            String year = String.valueOf(random.nextInt(currentYear - 2000 + 1) + 2000);

            list.add(new TaxInfo(recordId, name, id, income, deduction, attachedFile, year));
        }

        return list;
    }
}
