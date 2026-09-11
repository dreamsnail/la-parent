package com.kylin.common.redis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * redis服务
 * @author wuhao
 * @version 1.0 - 2019-08-19
 */
@Component
public class RedisService {

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     */
    public <T> void setCacheObject(final String key, final T value)
    {
        redisTemplate.opsForValue().set(key, value);
    }


    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     * @param timeout 时间
     */
    public <T> void setCacheObject(final String key, final T value, final long timeout)
    {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     * @param timeout 时间
     * @param timeUnit 时间颗粒度
     */
    public <T> void setCacheObject(final String key, final T value, final long timeout, final TimeUnit timeUnit)
    {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 设置有效时间
     *
     * @param key Redis键
     * @param timeout 超时时间
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout)
    {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置有效时间
     *
     * @param key Redis键
     * @param timeout 超时时间
     * @param unit 时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit)
    {
        return redisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key)
    {
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        return operation.get(key);
    }

    /**
     * 删除单个对象
     *
     * @param key
     */
    public boolean deleteObject(final String key)
    {
        return redisTemplate.delete(key);
    }

    /**
     * 删除集合对象
     *
     * @param collection 多个对象
     * @return
     */
//    public <T> long deleteObject(final Collection<T> collection)
//    {
//        return redisTemplate.delete(collection);
//    }

    /**
     * 缓存List数据
     *
     * @param key 缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象
     */
    public <T> long setCacheList(final String key, final List<T> dataList)
    {
        // Redis 的 rightPushAll 不接受空集合，直接调会抛
        // IllegalArgumentException: Values must not be 'null' or empty。
        // "没有数据"是业务上完全正常的情况（比如广告位一条都没配），
        // 不该让每个调用方都自己记得先判空，这里统一挡掉。
        if (dataList == null || dataList.isEmpty()) {
            return 0;
        }
        Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
        return count == null ? 0 : count;
    }

    public long setDataObjectList(final String key, final List<Object> dataList)
    {
        if (dataList == null || dataList.isEmpty()) {
            return 0;
        }
        Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
        return count == null ? 0 : count;
    }


    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    public <T> List<T> getCacheList(final String key)
    {
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * 列表获取
     * @return
     */
    public List<Object> lRange(String key, long l, long l1){
        ListOperations<String, Object> list = redisTemplate.opsForList();
        return list.range(key,l,l1);
    }

    /**
     * 从右侧插入单个元素到List
     *
     * @param key 缓存的键值
     * @param value 要插入的值
     * @return 插入后列表的长度
     */
    public <T> long rightPush(final String key, final T value)
    {
        Long count = redisTemplate.opsForList().rightPush(key, value);
        return count == null ? 0 : count;
    }

    /**
     * 获取List的全部内容并删除已获取的值
     *
     * @param key 缓存的键值
     * @return 列表的全部内容
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getAndDeleteList(final String key)
    {
        ListOperations<String, T> listOps = redisTemplate.opsForList();
        List<T> result = listOps.range(key, 0, -1);
        if (result != null && !result.isEmpty()) {
            redisTemplate.delete(key);
        }
        return result;
    }

    /**
     * 缓存Set
     *
     * @param key 缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    public <T> long setCacheSet(final String key, final Set<T> dataSet)
    {
        Long count = redisTemplate.opsForSet().add(key, dataSet);
        return count == null ? 0 : count;
    }

    /**
     * 向Set中添加成员
     *
     * @param key 缓存键值
     * @param values 要添加的成员
     * @return 成功添加的成员数量
     */
    public <T> long sAdd(final String key, final T... values)
    {
        Long count = redisTemplate.opsForSet().add(key, values);
        return count == null ? 0 : count;
    }

    /**
     * 获得缓存的set
     *
     * @param key 缓存键值
     * @return Set集合
     */
    public <T> Set<T> getCacheSet(final String key)
    {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 获取Set的大小
     *
     * @param key 缓存键值
     * @return Set的成员数量
     */
    public long sSize(final String key)
    {
        Long size = redisTemplate.opsForSet().size(key);
        return size == null ? 0 : size;
    }

    /**
     * 判断Set中是否包含某个成员
     *
     * @param key 缓存键值
     * @param value 要判断的成员
     * @return true=存在；false=不存在
     */
    public <T> boolean sIsMember(final String key, final T value)
    {
        Boolean isMember = redisTemplate.opsForSet().isMember(key, value);
        return isMember != null && isMember;
    }

    /**
     * 从Set中移除成员
     *
     * @param key 缓存键值
     * @param values 要移除的成员
     * @return 成功移除的成员数量
     */
    public <T> long sRemove(final String key, final T... values)
    {
        Long count = redisTemplate.opsForSet().remove(key, values);
        return count == null ? 0 : count;
    }

    /**
     * 随机获取Set中的一个成员（不删除）
     *
     * @param key 缓存键值
     * @return 随机成员
     */
    public <T> T sRandomMember(final String key)
    {
        return (T) redisTemplate.opsForSet().randomMember(key);
    }

    /**
     * 随机获取Set中的多个成员（不删除）
     *
     * @param key 缓存键值
     * @param count 获取的数量
     * @return 随机成员列表
     */
    public <T> List<T> sRandomMembers(final String key, final long count)
    {
        return redisTemplate.opsForSet().randomMembers(key, count);
    }

    /**
     * 随机获取Set中的多个不重复成员（不删除）
     *
     * @param key 缓存键值
     * @param count 获取的数量
     * @return 随机成员集合
     */
    public <T> Set<T> sDistinctRandomMembers(final String key, final long count)
    {
        return redisTemplate.opsForSet().distinctRandomMembers(key, count);
    }

    /**
     * 随机弹出Set中的一个成员（删除）
     *
     * @param key 缓存键值
     * @return 弹出的成员
     */
    public <T> T sPop(final String key)
    {
        return (T) redisTemplate.opsForSet().pop(key);
    }

    /**
     * 随机弹出Set中的多个成员（删除）
     *
     * @param key 缓存键值
     * @param count 弹出的数量
     * @return 弹出的成员列表
     */
    public <T> List<T> sPop(final String key, final long count)
    {
        return redisTemplate.opsForSet().pop(key, count);
    }

    /**
     * 将成员从源Set移动到目标Set
     *
     * @param sourceKey 源Set的键
     * @param value 要移动的成员
     * @param destKey 目标Set的键
     * @return true=移动成功；false=移动失败
     */
    public <T> boolean sMove(final String sourceKey, final T value, final String destKey)
    {
        Boolean result = redisTemplate.opsForSet().move(sourceKey, value, destKey);
        return result != null && result;
    }

    /**
     * 获取多个Set的交集
     *
     * @param key 第一个Set的键
     * @param otherKeys 其他Set的键
     * @return 交集结果
     */
    public <T> Set<T> sIntersect(final String key, final String... otherKeys)
    {
        return redisTemplate.opsForSet().intersect(key, Arrays.asList(otherKeys));
    }

    /**
     * 获取多个Set的交集并存储到目标Set
     *
     * @param key 第一个Set的键
     * @param otherKey 第二个Set的键
     * @param destKey 目标Set的键
     * @return 交集的成员数量
     */
    public long sIntersectAndStore(final String key, final String otherKey, final String destKey)
    {
        Long count = redisTemplate.opsForSet().intersectAndStore(key, otherKey, destKey);
        return count == null ? 0 : count;
    }

    /**
     * 获取多个Set的并集
     *
     * @param key 第一个Set的键
     * @param otherKeys 其他Set的键
     * @return 并集结果
     */
    public <T> Set<T> sUnion(final String key, final String... otherKeys)
    {
        return redisTemplate.opsForSet().union(key, Arrays.asList(otherKeys));
    }

    /**
     * 获取多个Set的并集并存储到目标Set
     *
     * @param key 第一个Set的键
     * @param otherKey 第二个Set的键
     * @param destKey 目标Set的键
     * @return 并集的成员数量
     */
    public long sUnionAndStore(final String key, final String otherKey, final String destKey)
    {
        Long count = redisTemplate.opsForSet().unionAndStore(key, otherKey, destKey);
        return count == null ? 0 : count;
    }

    /**
     * 获取多个Set的差集
     *
     * @param key 第一个Set的键
     * @param otherKeys 其他Set的键
     * @return 差集结果（在key中但不在otherKeys中的成员）
     */
    public <T> Set<T> sDifference(final String key, final String... otherKeys)
    {
        return redisTemplate.opsForSet().difference(key, Arrays.asList(otherKeys));
    }

    /**
     * 获取多个Set的差集并存储到目标Set
     *
     * @param key 第一个Set的键
     * @param otherKey 第二个Set的键
     * @param destKey 目标Set的键
     * @return 差集的成员数量
     */
    public long sDifferenceAndStore(final String key, final String otherKey, final String destKey)
    {
        Long count = redisTemplate.opsForSet().differenceAndStore(key, otherKey, destKey);
        return count == null ? 0 : count;
    }

    /**
     * 缓存Map
     *
     * @param key
     * @param dataMap
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap)
    {
        if (dataMap != null) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 获得缓存的Map
     *
     * @param key
     * @return
     */
    public <T> Map<String, T> getCacheMap(final String key)
    {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 往Hash中存入数据
     *
     * @param key Redis键
     * @param hKey Hash键
     * @param value 值
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value)
    {
        redisTemplate.opsForHash().put(key, hKey, value);
    }

    /**
     * 删除Hash中的数据
     *
     * @param key Redis键
     * @param hKey Hash键
     */
    public Long deleteCacheMapValue(final String key, final String hKey)
    {
        HashOperations hashOperations = redisTemplate.opsForHash();
        return hashOperations.delete(key, hKey);
    }

    /**
     * 获取Hash中的数据
     *
     * @param key Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    public <T> T getCacheMapValue(final String key, final String hKey)
    {
        HashOperations<String, String, T> opsForHash = redisTemplate.opsForHash();
        return opsForHash.get(key, hKey);
    }

    /**
     * 获取多个Hash中的数据
     *
     * @param key Redis键
     * @param hKeys Hash键集合
     * @return Hash对象集合
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys)
    {
        return redisTemplate.opsForHash().multiGet(key, hKeys);
    }

    /**
     * 获得缓存的Map大小
     *
     * @param key
     * @return
     */
    public Long getCacheMapLength(final String key) {
        return redisTemplate.opsForHash().size(key);
    }

    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(final String pattern)
    {
        return redisTemplate.keys(pattern);
    }

    /**
     * 判断缓存中是否有对应的value
     */
    public boolean exists(final String key) {
        return redisTemplate.hasKey(key);
    }


    public RedisTemplate getRedisTemplate() {
        return redisTemplate;
    }
}
