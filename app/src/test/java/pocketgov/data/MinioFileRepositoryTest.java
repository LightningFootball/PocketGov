package pocketgov.data;

import com.pocketgov.data.MinioFileRepository;
import com.pocketgov.data.FileRepository;
import com.pocketgov.util.IdGenerator;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class MinioFileRepositoryTest {

    private FileRepository fileRepository;
    private UUID fileId;
    private File testFile1;
    private File testFile2;
    private File downloadedFile;

    @Before
    public void setup() {
        fileRepository = new MinioFileRepository();
        fileId = IdGenerator.generateUuid();
        testFile1 = new File("goveaseTest1.txt");
        testFile2 = new File("goveaseTest2.txt");
        downloadedFile = new File("downloaded.txt");
    }

    @Test
    public void testFileOperations() throws Exception {
        // 1. 创建第一个测试文件
        createTestFile(testFile1, "goveaseTest1");

        // 2. 上传文件到MinIO
        try (FileInputStream fis = new FileInputStream(testFile1)) {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("Content-Type", "text/plain");
            fileRepository.uploadFile(fileId, fis, metadata);
        }

        assertTrue(fileRepository.fileExists(fileId));

        // 3. 创建第二个测试文件
        createTestFile(testFile2, "goveaseTest2");

        // 4. 更新文件
        try (FileInputStream fis = new FileInputStream(testFile2)) {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("Content-Type", "text/plain");
            fileRepository.updateFile(fileId, fis, metadata);
        }

        // 5. 检查文件是否存在
        assertTrue(fileRepository.fileExists(fileId));

        // 6. 下载文件
        try (InputStream is = fileRepository.downloadFile(fileId);
             FileOutputStream fos = new FileOutputStream(downloadedFile)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        // 验证下载的文件内容是否为更新后的内容
        String downloadedContent = new String(Files.readAllBytes(downloadedFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("goveaseTest2", downloadedContent);

        // 7. 删除文件
        boolean deleted = fileRepository.deleteFile(fileId);
        assertTrue(deleted);

        // 验证文件已被删除
        assertFalse(fileRepository.fileExists(fileId));
    }

    private void createTestFile(File file, String content) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    @After
    public void cleanup() {
        // 8. 清除本地测试文件
        if (testFile1.exists()) testFile1.delete();
        if (testFile2.exists()) testFile2.delete();
        if (downloadedFile.exists()) downloadedFile.delete();
    }
}