package com.famfin.famfin.repository;

import com.famfin.famfin.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByFamilyIdOrderByDateDesc(Long familyId);

    List<Transaction> findByFamilyIdAndDateBetweenOrderByDateDesc(
            Long familyId, LocalDate startDate, LocalDate endDate
    );

    List<Transaction> findByAccountIdOrderByDateDesc(Long accountId);

    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    // Consulta para calcular total de ingresos de una familia
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
            "WHERE t.family.id = :familyId AND t.type = 'INCOME'")
    BigDecimal getTotalIncomeByFamilyId(@Param("familyId") Long familyId);

    // Consulta para calcular total de gastos de una familia
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
            "WHERE t.family.id = :familyId AND t.type = 'EXPENSE'")
    BigDecimal getTotalExpenseByFamilyId(@Param("familyId") Long familyId);

    // Últimas 10 transacciones de una familia
    List<Transaction> findTop10ByFamilyIdOrderByCreatedAtDesc(Long familyId);
}