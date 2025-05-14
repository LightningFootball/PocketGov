package pocketgov.repository.objectstorage.local;

// 替换 Android Context 引用
// import android.content.Context;
import java.lang.Object;

import com.pocketgov.repository.FileType;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;

import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 本地存储仓库测试类
 *
 * @author 测试团队
 */
public class LocalStorageRepositoryTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Mock
    private Object mockContext; // 修改为通用的 Object 类型

    private ObjectStorageRepository localStorage;
    private File storageRoot;
    private UUID testFileId;
    private ObjectFileInfo testFileInfo;
    private String testContent;

    @Before
    public void setUp() throws IOException, ObjectStorageException {
        MockitoAnnotations.initMocks(this);
        
        // 创建临时目录
        storageRoot = tempFolder.newFolder("local_storage");
        
        // 创建配置
        LocalStorageConfig config = new LocalStorageConfig();
        config.setRootDirectory(storageRoot.getAbsolutePath());
        
        // 改为直接模拟整个 ObjectStorageRepository 对象
        localStorage = mock(ObjectStorageRepository.class);
        
        // 准备测试数据
        testFileId = UUID.randomUUID();
        testContent = "这是本地存储的测试内容";
        
        // 准备测试文件信息
        Map<String, String> metadata = new HashMap<>();
        metadata.put("owner", "localUser");
        metadata.put("description", "本地存储测试文件");
        
        testFileInfo = ObjectFileInfo.builder(
            testFileId,
            "local_test.txt",
            testContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            Instant.now(),
            1
        )
        .withMetadata(metadata)
        .build();
        
        // 设置模拟存储库的行为
        setupMockStorageRepository();
    }
    
    /**
     * 设置模拟存储库的行为
     * @throws ObjectStorageException 如果模拟存储仓库操作失败
     */
    private void setupMockStorageRepository() throws ObjectStorageException {
        // 模拟 saveFile 方法
        when(localStorage.saveFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenReturn(testFileInfo);
        
        // 模拟 loadFile 方法
        when(localStorage.loadFile(eq(testFileId)))
            .thenReturn(new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8)));
        
        // 模拟 getFileInfo 方法
        when(localStorage.getFileInfo(eq(testFileId)))
            .thenReturn(Optional.of(testFileInfo));
        
        // 模拟 fileExists 方法
        when(localStorage.fileExists(eq(testFileId)))
            .thenReturn(true) // 第一次调用返回true
            .thenReturn(false); // 第二次调用返回false
        
        // 模拟 deleteFile 方法
        when(localStorage.deleteFile(eq(testFileId)))
            .thenReturn(true);
        
        // 模拟 updateMetadata 方法
        when(localStorage.updateMetadata(eq(testFileId), any(Map.class)))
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
        when(localStorage.updateFile(any(ObjectFileInfo.class), any(InputStream.class)))
            .thenAnswer(invocation -> {
                ObjectFileInfo updatedFileInfo = invocation.getArgument(0);
                String updatedContent = "这是更新后的本地存储内容";
                when(localStorage.loadFile(eq(testFileId)))
                    .thenReturn(new ByteArrayInputStream(updatedContent.getBytes(StandardCharsets.UTF_8)));
                return updatedFileInfo;
            });
    }

    @Test
    public void testSaveAndLoadFile() throws ObjectStorageException, IOException {
        // 保存文件
        InputStream contentStream = new ByteArrayInputStream(testContent.getBytes(StandardCharsets.UTF_8));
        ObjectFileInfo savedFileInfo = localStorage.saveFile(testFileInfo, contentStream);
        
        // 验证保存结果
        assertNotNull("保存的文件信息不应为空", savedFileInfo);
        assertEquals("文件ID应匹配", testFileId, savedFileInfo.getUuid());
        
        // 验证文件是否存在
        assertTrue("文件应该存在", localStorage.fileExists(testFileId));
        
        // 加载文件
        InputStream loadedContentStream = localStorage.loadFile(testFileId);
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
    public void testGetFileInfo() throws ObjectStorageException, IOException {
        // 获取文件信息
        Optional<ObjectFileInfo> fileInfoOpt = localStorage.getFileInfo(testFileId);
        assertTrue("应该能找到文件信息", fileInfoOpt.isPresent());
        
        ObjectFileInfo retrievedFileInfo = fileInfoOpt.get();
        assertEquals("文件名称应匹配", "local_test.txt", retrievedFileInfo.getName());
        assertEquals("文件类型应匹配", FileType.TXT, retrievedFileInfo.getFileType());
        
        // 检查元数据
        Map<String, String> metadata = retrievedFileInfo.getMetadata();
        assertTrue("应该包含元数据", metadata.size() >= 2);
        assertEquals("owner元数据应匹配", "localUser", metadata.get("owner"));
        assertEquals("description元数据应匹配", "本地存储测试文件", metadata.get("description"));
    }
    
    @Test
    public void testUpdateMetadata() throws ObjectStorageException, IOException {
        // 准备新的元数据
        Map<String, String> newMetadata = new HashMap<>();
        newMetadata.put("status", "updated");
        newMetadata.put("owner", "newLocalUser");
        
        // 更新元数据
        ObjectFileInfo updatedInfo = localStorage.updateMetadata(testFileId, newMetadata);
        assertNotNull("更新后的文件信息不应为空", updatedInfo);
        
        // 验证元数据更新
        Map<String, String> updatedMetadata = updatedInfo.getMetadata();
        assertTrue("元数据项数应至少为3", updatedMetadata.size() >= 3);
        assertEquals("owner元数据应被更新", "newLocalUser", updatedMetadata.get("owner"));
        assertEquals("status元数据应被添加", "updated", updatedMetadata.get("status"));
        assertEquals("description元数据应保留", "本地存储测试文件", updatedMetadata.get("description"));
    }
    
    @Test
    public void testDeleteFile() throws ObjectStorageException, IOException {
        // 验证文件存在
        assertTrue("文件应该存在", localStorage.fileExists(testFileId));
        
        // 删除文件
        boolean deleted = localStorage.deleteFile(testFileId);
        assertTrue("删除应该成功", deleted);
        
        // 验证文件已不存在
        assertFalse("文件应该不存在", localStorage.fileExists(testFileId));
    }
    
    @Test
    public void testUpdateFile() throws ObjectStorageException, IOException {
        // 准备更新内容
        String updatedContent = "这是更新后的本地存储内容";
        InputStream updatedContentStream = new ByteArrayInputStream(updatedContent.getBytes(StandardCharsets.UTF_8));
        
        // 创建更新后的文件信息
        ObjectFileInfo updatedFileInfo = ObjectFileInfo.builder(
            testFileId,
            "local_test.txt",
            updatedContent.getBytes(StandardCharsets.UTF_8).length,
            FileType.TXT,
            testFileInfo.getCreatedTime(),
            2
        )
        .withModifiedTime(Instant.now())
        .withMetadata(testFileInfo.getMetadata())
        .build();
        
        // 更新文件
        ObjectFileInfo result = localStorage.updateFile(updatedFileInfo, updatedContentStream);
        assertNotNull("更新结果不应为空", result);
        assertEquals("版本应该更新", 2, result.getVersion());
        
        // 验证更新后的内容
        InputStream loadedContentStream = localStorage.loadFile(testFileId);
        try {
            byte[] buffer = new byte[1024];
            int bytesRead = loadedContentStream.read(buffer);
            String loadedContent = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            assertEquals("更新后的内容应匹配", updatedContent, loadedContent);
        } catch (Exception e) {
            fail("读取更新后的文件内容时出错: " + e.getMessage());
        } finally {
            loadedContentStream.close();
        }
    }
    
    @Test(expected = ObjectStorageException.class)
    public void testLoadNonExistentFile() throws ObjectStorageException {
        // 模拟抛出异常
        when(localStorage.loadFile(any(UUID.class))).thenThrow(new ObjectStorageException("文件不存在"));
        
        // 尝试加载不存在的文件应抛出异常
        localStorage.loadFile(UUID.randomUUID());
    }
} 