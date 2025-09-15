package com.hl7.client.infrastructure.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 优化的缓冲区管理器
 * 使用对象池模式管理StringBuilder实例，减少内存分配开销
 */
@Slf4j
@Component
public class OptimizedBufferManager {

    private static final int DEFAULT_INITIAL_CAPACITY = 4096;
    private static final int DEFAULT_MAX_CAPACITY = 65536;
    private static final int DEFAULT_POOL_SIZE = 10;

    private final ConcurrentLinkedQueue<StringBuilder> bufferPool;
    private final AtomicInteger poolSize;
    private final int maxPoolSize;
    private final int initialCapacity;
    private final int maxCapacity;

    /**
     * 构造函数
     */
    public OptimizedBufferManager() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_MAX_CAPACITY, DEFAULT_POOL_SIZE);
    }

    /**
     * 构造函数
     *
     * @param initialCapacity 初始容量
     * @param maxCapacity 最大容量
     * @param maxPoolSize 最大池大小
     */
    public OptimizedBufferManager(int initialCapacity, int maxCapacity, int maxPoolSize) {
        this.initialCapacity = initialCapacity;
        this.maxCapacity = maxCapacity;
        this.maxPoolSize = maxPoolSize;
        this.bufferPool = new ConcurrentLinkedQueue<>();
        this.poolSize = new AtomicInteger(0);

        // 预创建一些缓冲区
        preCreateBuffers();
    }

    /**
     * 预创建缓冲区
     */
    private void preCreateBuffers() {
        int preCreateCount = Math.min(5, maxPoolSize);
        for (int i = 0; i < preCreateCount; i++) {
            StringBuilder buffer = new StringBuilder(initialCapacity);
            bufferPool.offer(buffer);
            poolSize.incrementAndGet();
        }
        log.debug("预创建了 {} 个缓冲区", preCreateCount);
    }

    /**
     * 借用缓冲区
     *
     * @return StringBuilder实例
     */
    public StringBuilder borrowBuffer() {
        StringBuilder buffer = bufferPool.poll();
        if (buffer != null) {
            poolSize.decrementAndGet();
            // 确保缓冲区是空的
            buffer.setLength(0);
            log.trace("从池中借用缓冲区，当前池大小: {}", poolSize.get());
            return buffer;
        }

        // 池中没有可用缓冲区，创建新的
        log.trace("池中无可用缓冲区，创建新实例");
        return new StringBuilder(initialCapacity);
    }

    /**
     * 借用指定初始容量的缓冲区
     *
     * @param initialCapacity 初始容量
     * @return StringBuilder实例
     */
    public StringBuilder borrowBuffer(int initialCapacity) {
        if (initialCapacity <= this.initialCapacity) {
            return borrowBuffer();
        }

        // 如果需要更大的容量，直接创建新实例
        log.trace("需要更大容量 ({})，创建新实例", initialCapacity);
        return new StringBuilder(initialCapacity);
    }

    /**
     * 归还缓冲区
     *
     * @param buffer 要归还的缓冲区
     */
    public void returnBuffer(StringBuilder buffer) {
        if (buffer == null) {
            return;
        }

        // 检查缓冲区大小，如果太大则不放回池中
        if (buffer.capacity() > maxCapacity) {
            log.trace("缓冲区容量过大 ({})，不放回池中", buffer.capacity());
            return;
        }

        // 检查池大小，如果已满则不放回
        if (poolSize.get() >= maxPoolSize) {
            log.trace("缓冲区池已满，不放回池中");
            return;
        }

        // 清空缓冲区并放回池中
        buffer.setLength(0);
        if (bufferPool.offer(buffer)) {
            poolSize.incrementAndGet();
            log.trace("归还缓冲区到池中，当前池大小: {}", poolSize.get());
        }
    }


}
