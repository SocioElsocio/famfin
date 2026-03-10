package com.famfin.famfin.service;

import com.famfin.famfin.model.Family;
import com.famfin.famfin.model.User;
import com.famfin.famfin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registra un nuevo usuario ADMIN y crea su familia
     */
    @Transactional
    public User registerAdmin(String username, String password, String realName, Family family) {
        // Verificar que el username no exista
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        // Crear usuario ADMIN
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .realName(realName)
                .family(family)
                .role(User.Role.ADMIN)
                .build();

        return userRepository.save(user);
    }

    /**
     * Registra un nuevo miembro de la familia (solo puede hacerlo un ADMIN)
     */
    @Transactional
    public User registerMember(String username, String password, String realName, Family family) {
        // Verificar que el username no exista
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        // Crear usuario MEMBER
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .realName(realName)
                .family(family)
                .role(User.Role.MEMBER)
                .build();

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findByFamilyId(Long familyId) {
        return userRepository.findByFamilyId(familyId);
    }

    public boolean isAdmin(User user) {
        return user.getRole() == User.Role.ADMIN;
    }

    public Optional<User> findAdminByFamilyId(Long familyId) {
        return userRepository.findByFamilyIdAndRole(familyId, User.Role.ADMIN);
    }
}