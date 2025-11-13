package com.example.easiest_concurrency_issue.variable;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/variable")
@RequiredArgsConstructor
public class VariableController {

    private final VariableService variableService;

    @PostMapping("/stock")
    public Long postStock() {
        return variableService.increaseStock();
    }

    @PostMapping("/stock-reset")
    public void postStockReset() {
        variableService.resetStock();
    }

    @PostMapping("/stock-atomic")
    public Long postStockAtomic() {
        return variableService.increaseCounter();
    }

    @GetMapping("/stock")
    public Long getStock() {
        return variableService.getStock();
    }

    @GetMapping("/stock-atomic")
    public Long getStockAtomic() {
        return variableService.getCounter();
    }
}
