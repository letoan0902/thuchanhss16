package org.example.thuchanhss16.repository;

import org.example.thuchanhss16.model.TransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    // Method Query: tim tat ca bien lai cua 1 vi va co phan trang
    Page<TransactionHistory> findAllByWallet_Id(Long walletId, Pageable pageable);

    // Custom Query (HQL/JPQL): loc cac giao dich lon hon so tien truyen vao
    @Query("""
        SELECT t FROM TransactionHistory t
        WHERE t.amount > :amount
    """)
    List<TransactionHistory> findAllByAmountGreaterThan(@Param("amount") BigDecimal amount);
}
