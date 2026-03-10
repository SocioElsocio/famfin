package com.famfin.famfin.repository;

import com.famfin.famfin.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    List<User> findByFamilyId(Long familyId);

    boolean existsByUsername(String username);

    Optional<User> findByFamilyIdAndRole(Long familyId, User.Role role);
}