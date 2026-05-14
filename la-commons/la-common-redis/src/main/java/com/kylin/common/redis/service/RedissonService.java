package com.kylin.common.redis.service;

import org.redisson.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redisson分布式服务
 * 提供分布式锁、分布式集合等功能
 * 
 * @author wuhao
 */
@Component
public class RedissonService {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 获取分布式锁
     * 
     * @param lockKey 锁的键
     * @return 分布式锁对象
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 尝试获取锁（带超时）
     * 
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间
     * @param unit 时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit unit) {
        RLock lock = getLock(lockKey);
        try {
            return lock.tryLock(waitTime, leaseTime, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放锁
     * 
     * @param lockKey 锁的键
     */
    public void unlock(String lockKey) {
        RLock lock = getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 获取分布式信号量
     * 
     * @param name 信号量名称
     * @return 信号量对象
     */
    public RSemaphore getSemaphore(String name) {
        return redissonClient.getSemaphore(name);
    }

    /**
     * 获取分布式计数器
     * 
     * @param name 计数器名称
     * @return 原子长整型对象
     */
    public RAtomicLong getAtomicLong(String name) {
        return redissonClient.getAtomicLong(name);
    }

    /**
     * 获取分布式Map
     * 
     * @param name Map名称
     * @return 分布式Map对象
     */
    public <K, V> RMap<K, V> getMap(String name) {
        return redissonClient.getMap(name);
    }

    /**
     * 获取分布式Set
     * 
     * @param name Set名称
     * @return 分布式Set对象
     */
    public <V> RSet<V> getSet(String name) {
        return redissonClient.getSet(name);
    }

    /**
     * 获取分布式List
     * 
     * @param name List名称
     * @return 分布式List对象
     */
    public <V> RList<V> getList(String name) {
        return redissonClient.getList(name);
    }

    /**
     * 获取分布式队列
     * 
     * @param name 队列名称
     * @return 分布式队列对象
     */
    public <V> RQueue<V> getQueue(String name) {
        return redissonClient.getQueue(name);
    }

    /**
     * 获取分布式阻塞队列
     * 
     * @param name 队列名称
     * @return 分布式阻塞队列对象
     */
    public <V> RBlockingQueue<V> getBlockingQueue(String name) {
        return redissonClient.getBlockingQueue(name);
    }

    /**
     * 获取分布式延迟队列
     * 
     * @param name 队列名称
     * @return 分布式延迟队列对象
     */
    public <V> RDelayedQueue<V> getDelayedQueue(RBlockingQueue<V> destinationQueue) {
        return redissonClient.getDelayedQueue(destinationQueue);
    }

    /**
     * 获取发布订阅主题
     * 
     * @param name 主题名称
     * @return 发布订阅主题对象
     */
    public RTopic getTopic(String name) {
        return redissonClient.getTopic(name);
    }

    /**
     * 获取分布式限流器
     * 
     * @param name 限流器名称
     * @return 限流器对象
     */
    public RRateLimiter getRateLimiter(String name) {
        return redissonClient.getRateLimiter(name);
    }

    /**
     * 执行分布式锁内的代码
     * 
     * @param lockKey 锁的键
     * @param task 要执行的任务
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间
     * @param unit 时间单位
     * @return 是否执行成功
     */
    public boolean executeWithLock(String lockKey, Runnable task, long waitTime, long leaseTime, TimeUnit unit) {
        RLock lock = getLock(lockKey);
        try {
            if (lock.tryLock(waitTime, leaseTime, unit)) {
                try {
                    task.run();
                    return true;
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}