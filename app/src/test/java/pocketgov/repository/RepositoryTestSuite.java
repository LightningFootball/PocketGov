package pocketgov.repository;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import pocketgov.repository.datastructured.DataStorageRepositoryTest;
import pocketgov.repository.datastructured.file.FileDataStorageRepositoryTest;
import pocketgov.repository.objectstorage.ObjectStorageRepositoryTest;
import pocketgov.repository.objectstorage.local.LocalStorageRepositoryTest;
import pocketgov.repository.objectstorage.minio.MinioStorageRepositoryTest;
import pocketgov.repository.util.FileTypeUtilTest;

/**
 * Test suite for all tests in the repository module.
 * This suite aggregates all repository-related test classes to run them together.
 * 
 * @author Zerun Li
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        DataStorageRepositoryTest.class,
        FileDataStorageRepositoryTest.class,
        ObjectStorageRepositoryTest.class,
        MinioStorageRepositoryTest.class,
        LocalStorageRepositoryTest.class,
        FileTypeUtilTest.class
})
public class RepositoryTestSuite {
} 