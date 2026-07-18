package com.financial.repository;

import com.financial.entity.FinancialMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialMessageRepository extends JpaRepository<FinancialMessage, Long> {
}
