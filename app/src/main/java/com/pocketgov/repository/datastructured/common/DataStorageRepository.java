package com.pocketgov.repository.datastructured.common;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 定义结构化数据存储操作接口
 * 该接口规定了对数据记录进行基本CRUD操作的方法
 */
public interface DataStorageRepository {

    /**
     * 保存数据记录
     * @param record 要保存的数据记录
     * @return 保存成功返回true，否则返回false
     */
    boolean save(DataRecord<?> record);

    /**
     * 批量保存数据记录
     * @param records 要保存的数据记录列表
     * @return 保存成功的记录数量
     */
    int saveAll(List<DataRecord> records);

    /**
     * 根据键查询数据记录
     * @param key 数据记录的唯一标识
     * @return 包含查询结果的Optional对象
     */
    Optional<DataRecord> findByKey(UUID key);

    /**
     * 查询所有数据记录
     * @return 所有数据记录的列表
     */
    List<DataRecord> findAll();

    /**
     * 根据条件查询数据记录
     * @param query 查询条件
     * @return 符合条件的数据记录列表
     */
    List<DataRecord> findByQuery(String query);

    /**
     * 更新数据记录
     * @param record 要更新的数据记录
     * @return 更新成功返回true，否则返回false
     */
    boolean update(DataRecord<?> record);

    /**
     * 删除数据记录
     * @param key 要删除的数据记录的键
     * @return 删除成功返回true，否则返回false
     */
    boolean delete(UUID key);

    /**
     * 批量删除数据记录
     * @param keys 要删除的数据记录键列表
     * @return 成功删除的记录数量
     */
    int deleteAll(List<UUID> keys);

    /**
     * 清空所有数据记录
     * @return 清空成功返回true，否则返回false
     */
    boolean clear();

    /**
     * 获取存储库中记录的数量
     * @return 记录数量
     */
    long count();

    /**
     * 检查键是否存在
     * @param key 要检查的键
     * @return 键存在返回true，否则返回false
     */
    boolean exists(UUID key);
}