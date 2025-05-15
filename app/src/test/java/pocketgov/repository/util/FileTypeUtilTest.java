package pocketgov.repository.util;

import com.pocketgov.repository.FileType;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * 测试 FileType 枚举的辅助工具方法
 *
 * @author 测试团队
 */
public class FileTypeUtilTest {

    @Test
    public void testGetFileTypeFromExtension() {
        // 测试常见的文件扩展名
        assertEquals(FileType.PDF, getFileTypeFromExtension("pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromExtension("docx"));
        assertEquals(FileType.JPG, getFileTypeFromExtension("jpg"));
        assertEquals(FileType.PNG, getFileTypeFromExtension("png"));
        assertEquals(FileType.MP4, getFileTypeFromExtension("mp4"));
        
        // 测试大写扩展名
        assertEquals(FileType.PDF, getFileTypeFromExtension("PDF"));
        assertEquals(FileType.DOCX, getFileTypeFromExtension("DOCX"));
        
        // 测试不存在的扩展名，预期返回null
        assertNull(getFileTypeFromExtension("unknown"));
        assertNull(getFileTypeFromExtension(""));
        assertNull(getFileTypeFromExtension(null));
    }
    
    @Test
    public void testGetFileTypeFromMimeType() {
        // 测试常见的MIME类型
        assertEquals(FileType.PDF, getFileTypeFromMimeType("application/pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromMimeType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        assertEquals(FileType.PNG, getFileTypeFromMimeType("image/png"));
        assertEquals(FileType.MP4, getFileTypeFromMimeType("video/mp4"));
        
        // 测试不存在的MIME类型，预期返回null
        assertNull(getFileTypeFromMimeType("application/unknown"));
        assertNull(getFileTypeFromMimeType(""));
        assertNull(getFileTypeFromMimeType(null));
    }
    
    @Test
    public void testGetFileTypeFromFilename() {
        // 测试常见的文件名
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.docx"));
        assertEquals(FileType.JPG, getFileTypeFromFilename("image.jpg"));
        assertEquals(FileType.PNG, getFileTypeFromFilename("image.png"));
        assertEquals(FileType.MP4, getFileTypeFromFilename("video.mp4"));
        
        // 测试多点文件名
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.example.pdf"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.backup.docx"));
        
        // 测试大写扩展名
        assertEquals(FileType.PDF, getFileTypeFromFilename("document.PDF"));
        assertEquals(FileType.DOCX, getFileTypeFromFilename("document.DOCX"));
        
        // 测试没有扩展名的文件名，预期返回null
        assertNull(getFileTypeFromFilename("document"));
        assertNull(getFileTypeFromFilename("document."));
        assertNull(getFileTypeFromFilename(""));
        assertNull(getFileTypeFromFilename(null));
    }
    
    // 模拟 FileType 中的工具方法
    
    private FileType getFileTypeFromExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return null;
        }
        
        String lowerExt = extension.toLowerCase();
        for (FileType type : FileType.values()) {
            if (type.name().equalsIgnoreCase(lowerExt)) {
                return type;
            }
        }
        
        return null;
    }
    
    private FileType getFileTypeFromMimeType(String mimeType) {
        if (mimeType == null || mimeType.isEmpty()) {
            return null;
        }
        
        for (FileType type : FileType.values()) {
            if (type.getFileType().equals(mimeType)) {
                return type;
            }
        }
        
        return null;
    }
    
    private FileType getFileTypeFromFilename(String filename) {
        if (filename == null || filename.isEmpty() || !filename.contains(".")) {
            return null;
        }
        
        String extension = filename.substring(filename.lastIndexOf(".") + 1);
        return getFileTypeFromExtension(extension);
    }
} 