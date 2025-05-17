package com.pocketgov.search.util;

/**
 * Utility class to calculate the Levenshtein distance between two strings.
 * This is used for fuzzy matching in search queries.
 *
 * @author Jinrui Liu @u7832189
 */
public class LevenshteinDistanceUtil {

    /**
     * Calculates the Levenshtein distance between two strings.
     *
     * @param a First string
     * @param b Second string
     * @return The number of single-character edits required to change a into b.
     */
    public static int calculate(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                    dp[i][j] = Math.min(
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                            dp[i - 1][j - 1] + cost
                    );
                }
            }
        }

        return dp[a.length()][b.length()];
    }

    /**
     * Finds the closest match from a list of candidates based on Levenshtein distance.
     *
     * @param input      The input string to correct
     * @param candidates List of valid strings
     * @param threshold  Maximum allowed distance
     * @return Closest match or null if no match is good enough
     */
    public static String findClosest(String input, Iterable<String> candidates, int threshold) {
        if (candidates == null)
            return null;
        int minDistance = Integer.MAX_VALUE;
        String bestMatch = null;

        for (String candidate : candidates) {
            int dist = calculate(input.toLowerCase(), candidate.toLowerCase());
            if (dist < minDistance && dist <= threshold) {
                minDistance = dist;
                bestMatch = candidate;
            }
        }

        return bestMatch;
    }
}
