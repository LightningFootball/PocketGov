package com.pocketgov.config;

import java.io.IOException;
import java.util.Properties;

/**
 * MinioConfig is a utility class that loads configuration properties for MinIO from a properties file.
 * It provides static methods to access the MinIO endpoint, access key, secret key, and bucket name.
 *
 * @author Zerun Li
 */
public class MinioConfig {
    private static final String CONFIG_FILE = "minio.properties";
    private static String endpoint;
    private static String accessKey;
    private static String secretKey;
    private static String bucket;

    static {
        try {
            Properties props = new Properties();
            props.load(MinioConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE));
            endpoint  = props.getProperty("minio.endpoint");
            accessKey = props.getProperty("minio.accessKey");
            secretKey = props.getProperty("minio.secretKey");
            bucket    = props.getProperty("minio.bucket");
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to load MinIO config: " + CONFIG_FILE, e);
        }
    }

    public static String getEndpoint() { return endpoint; }
    public static String getAccessKey() { return accessKey; }
    public static String getSecretKey() { return secretKey; }
    public static String getBucket() { return bucket; }
}