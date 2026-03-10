package com.famfin.famfin.service;

import com.famfin.famfin.model.Family;
import com.famfin.famfin.model.SavingsAccount;
import com.famfin.famfin.repository.SavingsAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SavingsAccountService {

    private final SavingsAccountRepository savingsAccountRepository;

    @Transactional
    public SavingsAccount createAccount(String name, BigDecimal initialBalance,
                                        SavingsAccount.AccountType type, Family family) {
        SavingsAccount account = SavingsAccount.builder()
                .name(name)
                .initialBalance(initialBalance)
                .type(type)
                .family(family)
                .build();

        return savingsAccountRepository.save(account);
    }

    public List<SavingsAccount> findByFamilyId(Long familyId) {
        return savingsAccountRepository.findByFamilyIdOrderByCreatedAtDesc(familyId);
    }

    public Optional<SavingsAccount> findById(Long id) {
        return savingsAccountRepository.findById(id);
    }

    @Transactional
    public void deleteAccount(Long accountId) {
        savingsAccountRepository.deleteById(accountId);
    }

    /**
     * Calcula el balance total de todas las cuentas de una familia
     */
    public BigDecimal getTotalFamilyBalance(Long familyId) {
        List<SavingsAccount> accounts = findByFamilyId(familyId);
        return accounts.stream()
                .map(SavingsAccount::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}