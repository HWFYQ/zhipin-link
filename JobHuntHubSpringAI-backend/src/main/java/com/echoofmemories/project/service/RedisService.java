package com.echoofmemories.project.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务接口
 * 
 * @author Echo of Memories
 */
public interface RedisService {
    /**
     * 保存键值对
     */
    void set(String key, Object value);

    /**
     * 保存键值对并设置过期时间
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 获取值
     */
    Object get(String key);

    /**
     * 获取值并转换为指定类型
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 删除键
     */
    Boolean delete(String key);

    /**
     * 批量删除键
     */
    Long delete(List<String> keys);

    /**
     * 判断键是否存在
     */
    Boolean hasKey(String key);

    /**
     * 设置过期时间
     */
    Boolean expire(String key, long timeout, TimeUnit unit);

    /**
     * 获取过期时间
     */
    Long getExpire(String key, TimeUnit unit);

    /**
     * 递增
     */
    Long increment(String key);

    /**
     * 递增指定数量
     */
    Long increment(String key, long delta);

    /**
     * 递减
     */
    Long decrement(String key);

    /**
     * 递减指定数量
     */
    Long decrement(String key, long delta);

    /**
     * 获取符合pattern的所有key
     */
    Set<String> keys(String pattern);

    /**
     * Hash操作 - 设置field-value
     */
    void hPut(String key, String field, Object value);

    /**
     * Hash操作 - 批量设置field-value
     */
    void hPutAll(String key, Map<String, Object> map);

    /**
     * Hash操作 - 获取field对应的值
     */
    Object hGet(String key, String field);

    /**
     * Hash操作 - 获取所有field-value
     */
    Map<Object, Object> hGetAll(String key);

    /**
     * Hash操作 - 删除field
     */
    Long hDelete(String key, Object... fields);

    /**
     * List操作 - 左侧插入
     */
    Long lLeftPush(String key, Object value);

    /**
     * List操作 - 右侧插入
     */
    Long lRightPush(String key, Object value);

    /**
     * List操作 - 获取指定范围的元素
     */
    List<Object> lRange(String key, long start, long end);

    /**
     * List操作 - 获取列表长度
     */
    Long lSize(String key);

    /**
     * Set操作 - 添加元素
     */
    Long sAdd(String key, Object... values);

    /**
     * Set操作 - 获取所有元素
     */
    Set<Object> sMembers(String key);

    /**
     * Set操作 - 判断元素是否存在
     */
    Boolean sIsMember(String key, Object value);

    /**
     * Set操作 - 移除元素
     */
    Long sRemove(String key, Object... values);

    /**
     * ZSet操作 - 添加元素
     */
    Boolean zAdd(String key, Object value, double score);

    /**
     * ZSet操作 - 获取指定范围的元素
     */
    Set<Object> zRange(String key, long start, long end);

    /**
     * ZSet操作 - 获取指定范围的元素（按分数从高到低）
     */
    Set<Object> zReverseRange(String key, long start, long end);

    /**
     * ZSet操作 - 获取元素排名
     */
    Long zRank(String key, Object value);

    /**
     * ZSet操作 - 获取元素分数
     */
    Double zScore(String key, Object value);
}
