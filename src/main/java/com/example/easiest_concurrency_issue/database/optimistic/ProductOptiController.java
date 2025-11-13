package com.example.easiest_concurrency_issue.database.optimistic;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/opti")
@RequiredArgsConstructor
public class ProductOptiController {

    private final ProductOptiOrchestratorService service;

    @PostMapping("/stock")
    public Long postStock() {
        return service.increaseStockWithOpti();
    }

    @PostMapping("stock-redisson")
    public Long postStockRedisson() {
        return service.increaseStockWithRedisson();
    }
}
