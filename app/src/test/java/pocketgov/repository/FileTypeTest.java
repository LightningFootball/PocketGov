package pocketgov.repository;

import com.pocketgov.repository.FileType;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * 单元测试 {@link FileType} 枚举类
 *
 * @author 测试团队
 */
public class FileTypeTest {

    @Test
    public void testDocumentFileTypes() {
        assertEquals("application/pdf", FileType.PDF.getFileType());
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document", FileType.DOCX.getFileType());
        assertEquals("application/msword", FileType.DOC.getFileType());
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", FileType.XLSX.getFileType());
        assertEquals("application/vnd.ms-excel", FileType.XLS.getFileType());
        assertEquals("application/vnd.openxmlformats-officedocument.presentationml.presentation", FileType.PPTX.getFileType());
        assertEquals("application/vnd.ms-powerpoint", FileType.PPT.getFileType());
        assertEquals("text/plain", FileType.TXT.getFileType());
        assertEquals("application/json", FileType.JSON.getFileType());
        assertEquals("application/xml", FileType.XML.getFileType());
    }

    @Test
    public void testImageFileTypes() {
        assertEquals("image/jpeg", FileType.JPEG.getFileType());
        assertEquals("image/jpeg", FileType.JPG.getFileType());
        assertEquals("image/png", FileType.PNG.getFileType());
        assertEquals("image/gif", FileType.GIF.getFileType());
        assertEquals("image/bmp", FileType.BMP.getFileType());
        assertEquals("image/tiff", FileType.TIFF.getFileType());
        assertEquals("image/svg+xml", FileType.SVG.getFileType());
        assertEquals("image/webp", FileType.WEBP.getFileType());
        assertEquals("image/x-icon", FileType.ICO.getFileType());
    }

    @Test
    public void testVideoFileTypes() {
        assertEquals("video/mp4", FileType.MP4.getFileType());
        assertEquals("video/x-msvideo", FileType.AVI.getFileType());
        assertEquals("video/quicktime", FileType.MOV.getFileType());
        assertEquals("video/x-ms-wmv", FileType.WMV.getFileType());
        assertEquals("video/mpeg", FileType.MPEG.getFileType());
        assertEquals("video/x-flv", FileType.FLV.getFileType());
        assertEquals("video/webm", FileType.WEBM.getFileType());
        assertEquals("video/x-matroska", FileType.MKV.getFileType());
    }
} 