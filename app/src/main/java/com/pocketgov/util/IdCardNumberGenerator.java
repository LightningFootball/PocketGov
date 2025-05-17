package com.pocketgov.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * China ID Card Number Generator
 *
 * @author Zerun Li @u8014096
 */
public class IdCardNumberGenerator {
    // Weight factors, corresponding to each digit of the first 17 digits of the ID card
    private static final int[] WEIGHTS = {7, 9, 10, 5, 8, 4, 2,
                                          1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    // Check code mapping table: remainder -> check code character
    private static final char[] CHECK_CODES = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
    private static final Random RANDOM = new Random();

    // Example address code list - can be extended to a complete list of province, city, and county codes
    private static final String[] ADDRESS_CODES = {
        "110000", // Beijing
        "310000", // Shanghai
        "440100", // Guangzhou
        "440300", // Shenzhen
        "330100", // Hangzhou
        "510100"  // Chengdu
    };

    /**
     * Generates an ID card number with specified parameters
     * @param addressCode 6-digit address code
     * @param birthDate Date of birth
     * @param sequenceNumber Sequence number (1-999)
     * @return 18-digit ID card number string
     */
    public static String generateIdCard(String addressCode, LocalDate birthDate, int sequenceNumber) {
        // Validate address code format
        if (addressCode == null || !addressCode.matches("\\d{6}")) {
            throw new IllegalArgumentException("Address code must be 6 digits");
        }
        // Validate date of birth
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date cannot be null");
        }
        // Validate sequence number range
        if (sequenceNumber < 1 || sequenceNumber > 999) {
            throw new IllegalArgumentException("Sequence number must be between 1 and 999");
        }

        // Format date and sequence number
        String birthStr = birthDate.format(DateTimeFormatter.BASIC_ISO_DATE);
        String seqStr   = String.format("%03d", sequenceNumber);

        // Combine the first 17 digits
        String base17 = addressCode + birthStr + seqStr;
        // Calculate the check code
        char checkCode = calculateCheckCode(base17);
        return base17 + checkCode;
    }

    /**
     * Calculates the check code based on the first 17 digits (MOD 11-2)
     */
    private static char calculateCheckCode(String base17) {
        int sum = 0;
        for (int i = 0; i < WEIGHTS.length; i++) {
            int digit = Character.digit(base17.charAt(i), 10);
            sum += digit * WEIGHTS[i];
        }
        int mod = sum % 11;
        return CHECK_CODES[mod];
    }

    /**
     * Get the birth date from an ID card number
     * @param idCard 18-digit ID card number
     * @return Birth date
     */
    public static LocalDate getBirthDate(String idCard) {
        String birthDateStr = idCard.substring(6, 14);
        return LocalDate.parse(birthDateStr, DateTimeFormatter.BASIC_ISO_DATE);
    }

    /**
     * Generates a random ID card number test data: random address code, random date of birth (1970-2025), random sequence number
     * @return Random ID card number string
     */
    public static String generateRandomTestIdCard() {
        // Randomly select an address code
        String addressCode = ADDRESS_CODES[RANDOM.nextInt(ADDRESS_CODES.length)];
        // Random date of birth range: 1970-01-01 to 2000-01-01
        LocalDate start = LocalDate.of(1970, 1, 1);
        LocalDate end   = LocalDate.of(2000, 1, 1);
        long days = end.toEpochDay() - start.toEpochDay();
        LocalDate randomBirth = start.plusDays(RANDOM.nextInt((int) days + 1));
        // Random sequence number (1-999)
        int seq = RANDOM.nextInt(999) + 1;
        return generateIdCard(addressCode, randomBirth, seq);
    }

    /**
     * Generates a specific ID card number
     * @param addressCode 6-digit address code
     * @param birthDate Date of birth
     * @param sequenceNumber Sequence number (1-999)
     * @return 18-digit ID card number string
     */
    public static String generateSpecificIdCard(String addressCode, LocalDate birthDate, int sequenceNumber) {
        return generateIdCard(addressCode, birthDate, sequenceNumber);
    }
}