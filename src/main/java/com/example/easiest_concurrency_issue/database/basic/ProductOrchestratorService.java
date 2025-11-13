package com.example.easiest_concurrency_issue.database.basic;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class ProductOrchestratorService {

    private final ProductService productService;

    private final ReentrantLock lock = new ReentrantLock();

    public /*synchronized*/ Long increaseStockWithTran() {
        try {
            lock.lock();
            Long l = productService.increaseStock();
            return l;
        } catch (Exception e) {
        } finally {
            lock.unlock();
        }
        return -1L;
    }

    public Long increaseStockWithIsolation() {
        while (true) {
            try {
                return productService.increaseStock();
            } catch (Exception e) {
                System.out.println(e.toString());
            }
        }
    }

    private final RedissonClient redissonClient;

    public Long increaseStockWithRedisson() {
        RLock lock = redissonClient.getLock("lock");
        try {
            if (lock.tryLock(10, 5, TimeUnit.SECONDS)) {
                return productService.increaseStock();
            }
        } catch (Exception e) {
        } finally {
            lock.unlock();
        }
        return -1L;
    }

}
