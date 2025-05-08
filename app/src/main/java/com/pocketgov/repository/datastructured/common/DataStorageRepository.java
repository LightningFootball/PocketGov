package com.pocketgov.repository.datastructured.common;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * 定义结构化数据存储操作接口
 * 该接口规定了对数据记录进行基本CRUD操作的方法
 */
public interface DataStorageRepository {

    /**
     * 保存数据
     * @param data 要保存的数据
     * @return 保存成功返回true，否则返回false
     */
    <T> boolean write(UUID uuid,T data);

    /**
     * 根据键读取数据记录
     * @param uuid 数据记录的唯一标识
     * @param type 数据记录的类型
     * @return 包含查询结果的Optional对象
     */
    <T> T read(UUID uuid, java.lang.reflect.Type type);

    /**
     * 删除数据记录
     * @param key 要删除的数据记录的键
     * @return 删除成功返回true，否则返回false
     */
    boolean delete(UUID key);
}