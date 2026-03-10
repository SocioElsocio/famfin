package com.famfin.famfin.repository;

import com.famfin.famfin.model.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    List<SavingsAccount> findByFamilyId(Long familyId);

    List<SavingsAccount> findByFamilyIdOrderByCreatedAtDesc(Long familyId);
}