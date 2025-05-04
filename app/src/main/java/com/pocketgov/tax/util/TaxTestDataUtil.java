package com.pocketgov.tax.util;

import com.google.gson.reflect.TypeToken;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;
import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.util.IdGenerator;

import java.io.File;
import java.lang.reflect.Type;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for initializing tax test data.
 * Replaces passport data logic with TaxInfo.
 */
public class TaxTestDataUtil {

    private static final UUID TAX_INFO_UUID = IdGenerator.generateNameBasedUuid("user_tax_info_collection");
    private static final Type TAX_LIST_TYPE = new TypeToken<List<TaxInfo>>() {}.getType();
    private static final int NUMBER_OF_RECORDS = 500; // Adjustable size
    private static final Random RANDOM = new Random();

    private TaxTestDataUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes tax data into storage.
     *
     * @param storageContract The StorageContract instance used for storage interaction.
     * @return true if initialization is successful, false otherwise.
     */
    public static boolean initializeTestData(StorageContract storageContract) {
        // 1. Attempt to read existing data first
        StorageRequest<List<TaxInfo>> readRequest = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.READ)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .classType(TAX_LIST_TYPE)
                .build();

        try {
            StorageResponse<List<TaxInfo>> readResponse = storageContract.executeRequest(readRequest);
            if (readResponse.isSuccess() && readResponse.getData() != null && !readResponse.getData().isEmpty()) {
                System.out.println("Tax test data already exists. Skipping initialization.");
                return true;
            }
        } catch (Exception e) {
            System.err.println("Failed to read existing tax data. Proceeding with initialization.");
        }

        // 2. Generate and write mock data
        List<TaxInfo> sampleData = createSampleTaxInfoList();

        StorageRequest<List<TaxInfo>> writeRequest = new StorageRequest.Builder<List<TaxInfo>>()
                .operationType(OperationType.WRITE)
                .storageType(StorageType.STRUCTURED)
                .uuid(TAX_INFO_UUID)
                .data(sampleData)
                .build();

        try {
            StorageResponse<List<TaxInfo>> writeResponse = storageContract.executeRequest(writeRequest);
            if (!writeResponse.isSuccess()) {
                System.err.println("Failed to initialize tax test data: " + writeResponse.getMessage());
            }
            return writeResponse.isSuccess();
        } catch (Exception e) {
            System.err.println("Exception during tax data write: " + e.getMessage());
            return false;
        }
    }

    /**
     * Creates a list of sample TaxInfo objects.
     *
     * @return A list of simulated tax records.
     */
    private static List<TaxInfo> createSampleTaxInfoList() {
        List<TaxInfo> list = new ArrayList<>();

        for (int i = 0; i < NUMBER_OF_RECORDS; i++) {
            UUID recordId = UUID.randomUUID();
            String name = "User " + (i + 1);
            String taxPayerId = "TAX" + (1000 + i);
            double income = 50000 + RANDOM.nextDouble() * 100000;
            double deduction = 1000 + RANDOM.nextDouble() * 10000;
            File fakeFile = new File("mock_file_" + i + ".txt");
            Year year = Year.of(2020 + RANDOM.nextInt(5)); // Between 2020 and 2024

            //TaxInfo info = new TaxInfo(recordId, name, taxPayerId, income, deduction, fakeFile, year);
           // list.add(info);
        }

        return list;
    }
}
