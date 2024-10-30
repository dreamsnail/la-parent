package com.kylin.common.cache;

import com.alibaba.fastjson2.JSONObject;
import com.google.common.cache.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

/**
 * java内存缓存工具
 * 简单应用，未深入测试其性能问题，慎用
 *
 * @author wuhao
 * @version 1.0 - 2019/9/11
 */
public class GuavaCache {

    protected static Logger logger = LoggerFactory.getLogger(GuavaCache.class);

    private static GuavaCache instance;
    private static LoadingCache<String,Object> cache;

    public static synchronized GuavaCache getInstance(){
        if(instance == null){
            instance = new GuavaCache();
            cache = GuavaCache.init().build(
                    new CacheLoader<String, Object>() {
                        @Override
                        public Object load(String key) throws Exception {
                            System.out.println("load student " + key);
                            //DogInfo dogInfo = read();
                            //业务处理
                            Object Object = new Object();
                            logger.debug("【缓存读取】=="+ JSONObject.toJSONString(Object));
                            return Object;
                        }
                    }
            );
        }
        return instance;
    }

    public LoadingCache getCache(){
        return cache;
    }

    /**
     * 初始化
     * @return
     * @version 1.0  by wuhao at 2019/9/11
     */
    public static CacheBuilder<Object,Object> init(){
        CacheBuilder<Object, Object> cache
            //CacheBuilder的构造函数是私有的，只能通过其静态方法newBuilder()来获得CacheBuilder的实例
            = CacheBuilder.newBuilder()
            //设置并发级别为8，并发级别是指可以同时写缓存的线程数
            .concurrencyLevel(8)
            //设置写缓存后8秒钟过期
            .expireAfterWrite(8, TimeUnit.SECONDS)
            //设置缓存容器的初始容量为10
            .initialCapacity(10)
            //设置缓存最大容量为100，超过100之后就会按照LRU最近虽少使用算法来移除缓存项
            .maximumSize(100)
            //设置要统计缓存的命中率
            .recordStats()
            //设置缓存的移除通知
            .removalListener(new RemovalListener<Object, Object>() {
                @Override
                public void onRemoval(RemovalNotification<Object, Object> notification) {
                    logger.debug(String.format("%s was removed, cause is %s",notification.getKey(),notification.getCause()));
                }
            });
        return cache;
    }

    public static void main(String[] args) {

    }

}
