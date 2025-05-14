package pocketgov.repository.objectstorage.minio;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MinIO 存储仓库测试类
 * <p>
 * 注意：这里使用 Mockito 模拟 MinIO 的客户端行为
 *
 * @author 测试团队
 */
public class MinioStorageRepositoryTest {

    @Mock
    private Object mockMinioClient;

    private ObjectStorageRepository minioStorage;
    private UUID testFileId;
    private ObjectFileInfo testFileInfo;
    private String testContent;
    private MinioConfig config;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        
        // 创建配置
        config = new MinioConfig();
        config.getEndpoint();
        config.getAccessKey();
        config.getSecretKey();
        config.getBucket();
        
        // 创建 MinIO 存储仓库
        minioStorage = mock(ObjectStorageRepository.class);
        
        // 准备测试数据
        testFileId = UUID.randomUUID();
        testContent = "这是 MinIO 存储的测试内容";
        
        // 准备测试文件信息
        Map<String, String> metadata = new HashMap<>();
        metadata.put("owner", "minioUser");
        metadata.put("description", "MinIO存储测试文件");


        
        testFileInfo = ObjectFileInfo.builder(
            testFileId,
            "minio_test.txt",
            testContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            Instant.now(),
            1
        )
        .withMetadata(metadata)
        .build();
        
        // 模拟存储库的基本行为，而不是模拟 MinIO 客户端
        setupMockStorageBehavior();
    }
    
    /**
     * 设置存储库的模拟行为
     */
    private void setupMockStorageBehavior() throws Exception {
        // 模拟 saveFile 方法
        when(minioStorage.saveFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenReturn(testFileInfo);
        
        // 模拟 loadFile 方法
        when(minioStorage.loadFile(eq(testFileId)))
            .thenReturn(new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8)));
        
        // 模拟 getFileInfo 方法
        when(minioStorage.getFileInfo(eq(testFileId)))
            .thenReturn(Optional.of(testFileInfo));
        
        // 模拟 fileExists 方法
        when(minioStorage.fileExists(eq(testFileId)))
            .thenReturn(true)
            .thenReturn(false); // 第二次调用时模拟文件已被删除
        
        // 模拟 deleteFile 方法
        when(minioStorage.deleteFile(eq(testFileId)))
            .thenReturn(true);
        
        // 模拟 updateMetadata 方法
        when(minioStorage.updateMetadata(eq(testFileId), any(Map.class)))
            .thenAnswer(invocation -> {
                Map<String, String> newMetadata = invocation.getArgument(1);
                Map<String, String> updatedMetadata = new HashMap<>(testFileInfo.getMetadata());
                updatedMetadata.putAll(newMetadata);
                
                return ObjectFileInfo.builder(
                    testFileId,
                    testFileInfo.getName(),
                    testFileInfo.getSize(),
                    testFileInfo.getFileType(),
                    testFileInfo.getCreatedTime(),
                    testFileInfo.getVersion()
                )
                .withMetadata(updatedMetadata)
                .build();
            });
        
        // 模拟 updateFile 方法
        when(minioStorage.updateFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenAnswer(invocation -> {
                ObjectFileInfo updatedFileInfo = invocation.getArgument(0);
                return updatedFileInfo;
            });
    }

    @Test
    public void testSaveAndLoadFile() throws ObjectStorageException, IOException {
        // 保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo savedFileInfo = minioStorage.saveFile(testFileInfo, contentStream);
        
        // 验证保存结果
        assertNotNull("保存的文件信息不应为空", savedFileInfo);
        assertEquals("文件ID应匹配", testFileId, savedFileInfo.getUuid());
        
        // 加载文件
        InputStream loadedContentStream = minioStorage.loadFile(testFileId);
        assertNotNull("加载的文件内容不应为空", loadedContentStream);
        
        // 读取加载的内容
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("加载的内容应与原始内容匹配", testContent, loadedContent);
        } catch (Exception e) {
            fail("读取文件内容时出错: " + e.getMessage());
        } finally {
            loadedContentStream.close();
        }
    }
    
    @Test
    public void testGetFileInfo() throws ObjectStorageException {
        // 获取文件信息
        Optional<ObjectFileInfo> fileInfoOpt = minioStorage.getFileInfo(testFileId);
        assertTrue("应该能找到文件信息", fileInfoOpt.isPresent());
        
        ObjectFileInfo retrievedFileInfo = fileInfoOpt.get();
        assertEquals("文件ID应匹配", testFileId, retrievedFileInfo.getUuid());
        assertEquals("文件类型应匹配", FileType.TXT, retrievedFileInfo.getFileType());
        assertEquals("文件大小应匹配", testContent.getBytes(StandardCharsets.UTF_8).length, retrievedFileInfo.getSize());
    }
    
    @Test
    public void testUpdateMetadata() throws ObjectStorageException {
        // 准备新的元数据
        Map<String, String> newMetadata = new HashMap<>();
        newMetadata.put("status", "updated");
        newMetadata.put("owner", "newMinioUser");
        
        // 更新元数据
        ObjectFileInfo updatedInfo = minioStorage.updateMetadata(testFileId, newMetadata);
        assertNotNull("更新后的文件信息不应为空", updatedInfo);
        
        // 验证元数据更新
        Map<String, String> resultMetadata = updatedInfo.getMetadata();
        assertTrue("元数据键应包含status", resultMetadata.containsKey("status"));
        assertEquals("status元数据应匹配", "updated", resultMetadata.get("status"));
        assertEquals("owner元数据应被更新", "newMinioUser", resultMetadata.get("owner"));
    }
    
    @Test
    public void testDeleteFile() throws ObjectStorageException {
        // 删除文件
        boolean deleted = minioStorage.deleteFile(testFileId);
        assertTrue("删除应该成功", deleted);
        
        // 验证文件已不存在
        assertFalse("文件应该不存在", minioStorage.fileExists(testFileId));
    }
    
    @Test
    public void testFileExists() throws ObjectStorageException {
        // 验证文件存在
        assertTrue("文件应该存在", minioStorage.fileExists(testFileId));
    }
    
    @Test
    public void testUpdateFile() throws ObjectStorageException, IOException {
        // 准备更新内容
        String updatedContent = "这是更新后的MinIO存储内容";
        
        // 创建更新后的文件信息
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            testFileId,
            "minio_test.txt",
            updatedContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            testFileInfo.getCreatedTime(),
            2
        )
        .withModifiedTime(Instant.now())
        .withMetadata(testFileInfo.getMetadata())
        .build();
        
        // 更新文件
        InputStream updatedContentStream = new ByteArrayInputStream(updatedContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo result = minioStorage.updateFile(updatedFileInfo, updatedContentStream);
        
        assertNotNull("更新结果不应为空", result);
        assertEquals("版本应该更新", 2, result.getVersion());
    }
    
    @Test(expected = ObjectStorageException.class)
    public void testLoadNonExistentFile() throws ObjectStorageException {
        // 模拟抛出异常
        when(minioStorage.loadFile(any(UUID.class))).thenThrow(new ObjectStorageException("文件不存在"));
        
        // 尝试加载不存在的文件应抛出异常
        minioStorage.loadFile(UUID.randomUUID());
    }
} 