package com.example.easiest_concurrency_issue.database.optimistic;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductOptiRepository extends JpaRepository<ProductOptiEntity, Long> {
}
