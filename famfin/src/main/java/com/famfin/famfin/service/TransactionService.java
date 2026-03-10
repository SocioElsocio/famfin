package com.famfin.famfin.service;

import com.famfin.famfin.model.SavingsAccount;
import com.famfin.famfin.model.Transaction;
import com.famfin.famfin.model.User;
import com.famfin.famfin.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction createTransaction(String title, BigDecimal amount,
                                         Transaction.TransactionType type,
                                         String category, LocalDate date,
                                         User user, SavingsAccount account) {
        Transaction transaction = Transaction.builder()
                .title(title)
                .amount(amount)
                .type(type)
                .category(category)
                .date(date)
                .user(user)
                .account(account)
                .family(user.getFamily())
                .build();

        return transactionRepository.save(transaction);
    }

    public List<Transaction> findByFamilyId(Long familyId) {
        return transactionRepository.findByFamilyIdOrderByDateDesc(familyId);
    }

    public List<Transaction> findRecentByFamilyId(Long familyId) {
        return transactionRepository.findTop10ByFamilyIdOrderByCreatedAtDesc(familyId);
    }

    public List<Transaction> findByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByDateDesc(accountId);
    }

    public List<Transaction> findByUserId(Long userId) {
        return transactionRepository.findByUserIdOrderByDateDesc(userId);
    }

    public List<Transaction> findByFamilyIdAndDateRange(Long familyId, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByFamilyIdAndDateBetweenOrderByDateDesc(familyId, startDate, endDate);
    }

    public Optional<Transaction> findById(Long id) {
        return transactionRepository.findById(id);
    }

    @Transactional
    public void deleteTransaction(Long transactionId) {
        transactionRepository.deleteById(transactionId);
    }

    public BigDecimal getTotalIncome(Long familyId) {
        return transactionRepository.getTotalIncomeByFamilyId(familyId);
    }

    public BigDecimal getTotalExpense(Long familyId) {
        return transactionRepository.getTotalExpenseByFamilyId(familyId);
    }

    /**
     * Calcula el balance neto (ingresos - gastos)
     */
    public BigDecimal getNetBalance(Long familyId) {
        BigDecimal income = getTotalIncome(familyId);
        BigDecimal expense = getTotalExpense(familyId);
        return income.subtract(expense);
    }
}