package com.pocketgov.repository.datastructured.common;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 数据记录类，用于统一定义存储数据对象
 * @param <T> 内容的类型
 */
public class DataRecord<T> {
    private String key;
    private T content;
    private LocalDateTime createdTime;

    // 默认构造函数
    public DataRecord() {
        this.createdTime = LocalDateTime.now();
    }

    // 带key和content的构造函数
    public DataRecord(String key, T content) {
        this.key = key;
        this.content = content;
        this.createdTime = LocalDateTime.now();
    }

    // 完整的构造函数
    public DataRecord(String key, T content, LocalDateTime createdTime) {
        this.key = key;
        this.content = content;
        this.createdTime = createdTime;
    }

    // Getters和Setters
    public UUID getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public T getContent() {
        return content;
    }

    public void setContent(T content) {
        this.content = content;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    @Override
    public String toString() {
        return "DataRecord{" +
                "key='" + key + '\'' +
                ", content=" + content +
                ", createdTime=" + createdTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataRecord<?> that = (DataRecord<?>) o;
        return Objects.equals(key, that.key) &&
                Objects.equals(content, that.content) &&
                Objects.equals(createdTime, that.createdTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, content, createdTime);
    }
}
