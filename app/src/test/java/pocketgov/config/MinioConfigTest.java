package pocketgov.config;

import org.junit.Test;
import static org.junit.Assert.*;

import com.pocketgov.repository.objectstorage.minio.MinioConfig;

/**
 * Unit tests for the MinioConfig class
 *
 * @author Zerun Li
 */
public class MinioConfigTest {
    @Test
    public void testConfigValuesNotNull() {
        assertNotNull(MinioConfig.getEndpoint());
        assertNotNull(MinioConfig.getAccessKey());
        assertNotNull(MinioConfig.getSecretKey());
        assertNotNull(MinioConfig.getBucket());
    }
}