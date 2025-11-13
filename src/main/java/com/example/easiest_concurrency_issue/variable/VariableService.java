package com.example.easiest_concurrency_issue.variable;

import lombok.Getter;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@Getter
@Service
public class VariableService {

    private Long stock = 0L;

    private final AtomicLong counter = new AtomicLong();

//    private final ReentrantLock lock = new ReentrantLock();

    public void resetStock() {
        stock = 0L;
    }

    public /*synchronized*/ Long increaseStock() {
//        lock.lock();
        stock = stock + 1;
//        lock.unlock();
        return stock;
    }

    public Long increaseCounter() {
        return counter.incrementAndGet();
    }

    public Long getCounter() {
        return counter.get();
    }
}
