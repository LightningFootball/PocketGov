package pocketgov.repository.datastructured;

import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import pocketgov.repository.mockClasses.MockDataStorageRepository;

import static org.junit.Assert.*;

/**
 * 数据存储仓库接口实现的单元测试
 *
 * @author 测试团队
 */
public class DataStorageRepositoryTest {

    private DataStorageRepository dataStorage;

    @Before
    public void setUp() {
        dataStorage = new MockDataStorageRepository();
    }

    @Test
    public void testWriteAndReadString() {
        // 测试简单字符串的写入和读取
        UUID uuid = UUID.randomUUID();
        String testData = "测试数据";
        
        // 写入数据
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("写入应该成功", writeResult);
        
        // 读取数据
        String readData = dataStorage.read(uuid, String.class);
        assertNotNull("读取的数据不应为空", readData);
        assertEquals("读取的数据应匹配写入的数据", testData, readData);
    }
    
    @Test
    public void testWriteAndReadInteger() {
        // 测试整数的写入和读取
        UUID uuid = UUID.randomUUID();
        Integer testData = 12345;
        
        // 写入数据
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("写入应该成功", writeResult);
        
        // 读取数据
        Integer readData = dataStorage.read(uuid, Integer.class);
        assertNotNull("读取的数据不应为空", readData);
        assertEquals("读取的数据应匹配写入的数据", testData, readData);
    }
    
    @Test
    public void testWriteAndReadComplexObject() {
        // 测试复杂对象的写入和读取
        UUID uuid = UUID.randomUUID();
        TestPerson testData = new TestPerson("张三", 30, Instant.now());
        
        // 写入数据
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("写入应该成功", writeResult);
        
        // 读取数据
        TestPerson readData = dataStorage.read(uuid, TestPerson.class);
        assertNotNull("读取的数据不应为空", readData);
        assertEquals("姓名应匹配", testData.getName(), readData.getName());
        assertEquals("年龄应匹配", testData.getAge(), readData.getAge());
        assertEquals("创建时间应匹配", testData.getCreatedAt().toString(), readData.getCreatedAt().toString());
    }
    
    @Test
    public void testWriteAndReadList() {
        // 测试列表的写入和读取
        UUID uuid = UUID.randomUUID();
        List<String> testData = Arrays.asList("项目1", "项目2", "项目3");
        
        // 写入数据
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("写入应该成功", writeResult);
        
        // 读取数据 - 使用 TypeToken 获取带泛型的类型
        List<String> readData = dataStorage.read(uuid, new com.google.gson.reflect.TypeToken<List<String>>(){}.getType());
        assertNotNull("读取的数据不应为空", readData);
        assertEquals("列表大小应匹配", testData.size(), readData.size());
        assertEquals("列表内容应匹配", testData, readData);
    }
    
    @Test
    public void testWriteAndReadMap() {
        // 测试映射的写入和读取
        UUID uuid = UUID.randomUUID();
        Map<String, Object> testData = new HashMap<>();
        testData.put("name", "张三");
        testData.put("age", 30);
        testData.put("isActive", true);
        
        // 写入数据
        boolean writeResult = dataStorage.write(uuid, testData);
        assertTrue("写入应该成功", writeResult);
        
        // 读取数据
        Map<String, Object> readData = dataStorage.read(uuid, 
                new com.google.gson.reflect.TypeToken<Map<String, Object>>(){}.getType());
        assertNotNull("读取的数据不应为空", readData);
        assertEquals("映射大小应匹配", testData.size(), readData.size());
        assertEquals("name 值应匹配", testData.get("name"), readData.get("name"));
        assertEquals("映射内容应包含所有键", testData.keySet(), readData.keySet());
    }
    
    @Test
    public void testDelete() {
        // 测试数据的删除
        UUID uuid = UUID.randomUUID();
        String testData = "要删除的数据";
        
        // 写入数据
        dataStorage.write(uuid, testData);
        
        // 验证数据存在
        String readData = dataStorage.read(uuid, String.class);
        assertNotNull("数据应该存在", readData);
        
        // 删除数据
        boolean deleteResult = dataStorage.delete(uuid);
        assertTrue("删除应该成功", deleteResult);
        
        // 验证数据已被删除
        readData = dataStorage.read(uuid, String.class);
        assertNull("数据应该已被删除", readData);
    }
    
    @Test
    public void testDeleteNonExistentData() {
        // 测试删除不存在的数据
        UUID uuid = UUID.randomUUID();
        
        // 尝试删除不存在的数据
        boolean deleteResult = dataStorage.delete(uuid);
        assertFalse("删除不存在的数据应返回 false", deleteResult);
    }
    
    @Test
    public void testReadNonExistentData() {
        // 测试读取不存在的数据
        UUID uuid = UUID.randomUUID();
        
        // 尝试读取不存在的数据
        String readData = dataStorage.read(uuid, String.class);
        assertNull("读取不存在的数据应返回 null", readData);
    }
    
    @Test
    public void testOverwriteData() {
        // 测试覆盖已存在的数据
        UUID uuid = UUID.randomUUID();
        String originalData = "原始数据";
        String newData = "新数据";
        
        // 写入原始数据
        dataStorage.write(uuid, originalData);
        
        // 覆盖写入新数据
        boolean writeResult = dataStorage.write(uuid, newData);
        assertTrue("覆盖写入应该成功", writeResult);
        
        // 读取数据并验证是否被覆盖
        String readData = dataStorage.read(uuid, String.class);
        assertEquals("数据应该被新值覆盖", newData, readData);
    }
    
    /**
     * 用于测试的简单POJO类
     */
    public static class TestPerson {
        private String name;
        private int age;
        private Instant createdAt;
        
        // 无参构造函数，用于反序列化
        public TestPerson() {
        }
        
        public TestPerson(String name, int age, Instant createdAt) {
            this.name = name;
            this.age = age;
            this.createdAt = createdAt;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public int getAge() {
            return age;
        }
        
        public void setAge(int age) {
            this.age = age;
        }
        
        public Instant getCreatedAt() {
            return createdAt;
        }
        
        public void setCreatedAt(Instant createdAt) {
            this.createdAt = createdAt;
        }
    }
} 