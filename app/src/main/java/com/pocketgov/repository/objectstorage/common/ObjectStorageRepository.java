package com.pocketgov.repository.objectstorage.common;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 对象存储仓库接口，定义对象存储的核心操作
 * <p>
 * 该接口为所有对象存储实现提供统一的抽象
 *
 * @author Zerun Li @u8014096
 */
public interface ObjectStorageRepository {

    /**
     * 保存文件到对象存储
     *
     * @param fileInfo 文件信息对象
     * @param content 文件内容流
     * @return 保存成功的文件信息
     * @throws ObjectStorageException 存储操作异常
     */
    ObjectFileInfo saveFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException;

    /**
     * 加载文件内容
     *
     * @param fileId 文件ID
     * @return 文件内容流
     * @throws ObjectStorageException 存储操作异常
     */
    InputStream loadFile(UUID fileId) throws ObjectStorageException;

    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息对象，如果不存在返回空Optional
     * @throws ObjectStorageException 存储操作异常
     */
    Optional<ObjectFileInfo> getFileInfo(UUID fileId) throws ObjectStorageException;

    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @return 是否删除成功
     * @throws ObjectStorageException 存储操作异常
     */
    boolean deleteFile(UUID fileId) throws ObjectStorageException;

    /**
     * 检查文件是否存在
     *
     * @param fileId 文件ID
     * @return 文件是否存在
     * @throws ObjectStorageException 存储操作异常
     */
    boolean fileExists(UUID fileId) throws ObjectStorageException;

    /**
     * 更新文件内容
     *
     * @param fileInfo 更新的文件信息
     * @param content 更新的文件内容流
     * @return 更新后的文件信息
     * @throws ObjectStorageException 存储操作异常
     */
    ObjectFileInfo updateFile(ObjectFileInfo fileInfo, InputStream content) throws ObjectStorageException;

    /**
     * 更新文件元数据
     *
     * @param fileId 文件ID
     * @param metadata 要更新的元数据
     * @return 更新后的文件信息
     * @throws ObjectStorageException 存储操作异常
     */
    ObjectFileInfo updateMetadata(UUID fileId, Map<String, String> metadata) throws ObjectStorageException;
}