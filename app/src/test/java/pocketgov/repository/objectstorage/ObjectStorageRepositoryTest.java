package pocketgov.repository.objectstorage;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import pocketgov.repository.mockClasses.MockObjectStorageRepository;

import static org.junit.Assert.*;

/**
 * 对象存储仓库接口实现的单元测试
 *
 * @author 测试团队
 */
public class ObjectStorageRepositoryTest {

    private ObjectStorageRepository objectStorage;
    private UUID testFileId;
    private ObjectFileInfo testFileInfo;
    private String testContent;

    @Before
    public void setUp() {
        objectStorage = new MockObjectStorageRepository();
        testFileId = UUID.randomUUID();
        testContent = "这是测试内容";
        
        // 准备测试文件信息
        Map<String, String> metadata = new HashMap<>();
        metadata.put("owner", "testUser");
        metadata.put("description", "测试文件");
        
        testFileInfo = ObjectFileInfo.builder(
            testFileId,
            "test.txt",
            testContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            Instant.now(),
            1
        )
        .withMetadata(metadata)
        .build();
    }

    @Test
    public void testSaveAndLoadFile() throws ObjectStorageException {
        // 保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo savedFileInfo = objectStorage.saveFile(testFileInfo, contentStream);
        
        // 验证保存结果
        assertNotNull("保存的文件信息不应为空", savedFileInfo);
        assertEquals("文件ID应匹配", testFileId, savedFileInfo.getUuid());
        
        // 加载文件
        InputStream loadedContentStream = objectStorage.loadFile(testFileId);
        assertNotNull("加载的文件内容不应为空", loadedContentStream);
        
        // 读取加载的内容
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("加载的内容应与原始内容匹配", testContent, loadedContent);
        } catch (Exception e) {
            fail("读取文件内容时出错: " + e.getMessage());
        }
    }

    @Test
    public void testGetFileInfo() throws ObjectStorageException {
        // 保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // 获取文件信息
        Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(testFileId);
        assertTrue("应该能找到文件信息", fileInfoOpt.isPresent());
        
        ObjectFileInfo retrievedFileInfo = fileInfoOpt.get();
        assertEquals("文件名称应匹配", "test.txt", retrievedFileInfo.getName());
        assertEquals("文件类型应匹配", FileType.TXT, retrievedFileInfo.getFileType());
        assertEquals("文件大小应匹配", testContent.getBytes(StandardCharsets.UTF_8).length, retrievedFileInfo.getSize());
        
        // 检查元数据
        Map<String, String> metadata = retrievedFileInfo.getMetadata();
        assertEquals("元数据项数应为2", 2, metadata.size());
        assertEquals("owner元数据应匹配", "testUser", metadata.get("owner"));
        assertEquals("description元数据应匹配", "测试文件", metadata.get("description"));
    }

    @Test
    public void testUpdateFile() throws ObjectStorageException {
        // 先保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // 准备更新内容
        String updatedContent = "这是更新后的内容";
        InputStream updatedContentStream = new ByteArrayInputStream(updatedContent.getBytes(StandardCharsets.UTF_8));
        
        // 创建更新后的文件信息
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            testFileId,
            "test.txt",
            updatedContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            testFileInfo.getCreatedTime(),
            2
        )
        .withModifiedTime(Instant.now())
        .withMetadata(testFileInfo.getMetadata())
        .build();
        
        // 更新文件
        ObjectFileInfo result = objectStorage.updateFile(updatedFileInfo, updatedContentStream);
        assertNotNull("更新结果不应为空", result);
        assertEquals("版本应该更新", 2, result.getVersion());
        
        // 验证更新后的内容
        InputStream loadedContentStream = objectStorage.loadFile(testFileId);
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("更新后的内容应匹配", updatedContent, loadedContent);
        } catch (Exception e) {
            fail("读取更新后的文件内容时出错: " + e.getMessage());
        }
    }

    @Test
    public void testUpdateMetadata() throws ObjectStorageException {
        // 先保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // 准备新的元数据
        Map<String, String> newMetadata = new HashMap<>();
        newMetadata.put("status", "updated");
        newMetadata.put("owner", "newUser"); // 覆盖现有键
        
        // 更新元数据
        ObjectFileInfo updatedInfo = objectStorage.updateMetadata(testFileId, newMetadata);
        assertNotNull("更新后的文件信息不应为空", updatedInfo);
        
        // 验证元数据更新
        Map<String, String> updatedMetadata = updatedInfo.getMetadata();
        assertEquals("元数据项数应为3", 3, updatedMetadata.size());
        assertEquals("owner元数据应被更新", "newUser", updatedMetadata.get("owner"));
        assertEquals("status元数据应被添加", "updated", updatedMetadata.get("status"));
        assertEquals("description元数据应保留", "测试文件", updatedMetadata.get("description"));
    }

    @Test
    public void testDeleteFile() throws ObjectStorageException {
        // 先保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // 验证文件存在
        assertTrue("文件应该存在", objectStorage.fileExists(testFileId));
        
        // 删除文件
        boolean deleted = objectStorage.deleteFile(testFileId);
        assertTrue("删除应该成功", deleted);
        
        // 验证文件已不存在
        assertFalse("文件应该不存在", objectStorage.fileExists(testFileId));
        
        // 尝试获取已删除文件的信息
        Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(testFileId);
        assertFalse("不应该找到已删除文件的信息", fileInfoOpt.isPresent());
    }

    @Test(expected = ObjectStorageException.class)
    public void testLoadNonExistentFile() throws ObjectStorageException {
        // 尝试加载不存在的文件应抛出异常
        objectStorage.loadFile(UUID.randomUUID());
    }

    @Test
    public void testFileExists() throws ObjectStorageException {
        // 保存文件前检查
        assertFalse("文件不应存在", objectStorage.fileExists(testFileId));
        
        // 保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.saveFile(testFileInfo, contentStream);
        
        // 保存文件后检查
        assertTrue("文件应该存在", objectStorage.fileExists(testFileId));
    }

    @Test(expected = ObjectStorageException.class)
    public void testUpdateNonExistentFile() throws ObjectStorageException {
        // 尝试更新不存在的文件应抛出异常
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        objectStorage.updateFile(testFileInfo, contentStream);
    }

    @Test(expected = ObjectStorageException.class)
    public void testUpdateMetadataForNonExistentFile() throws ObjectStorageException {
        // 尝试为不存在的文件更新元数据应抛出异常
        Map<String, String> metadata = new HashMap<>();
        metadata.put("test", "value");
        objectStorage.updateMetadata(UUID.randomUUID(), metadata);
    }
} 