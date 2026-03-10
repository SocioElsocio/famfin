package com.famfin.famfin.service;

import com.famfin.famfin.model.Family;
import com.famfin.famfin.repository.FamilyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FamilyService {

    private final FamilyRepository familyRepository;

    @Transactional
    public Family createFamily(String familyName) {
        Family family = Family.builder()
                .name(familyName)
                .build();
        return familyRepository.save(family);
    }

    public Optional<Family> findById(Long id) {
        return familyRepository.findById(id);
    }

    public Optional<Family> findByName(String name) {
        return familyRepository.findByName(name);
    }

    public Family save(Family family) {
        return familyRepository.save(family);
    }
}