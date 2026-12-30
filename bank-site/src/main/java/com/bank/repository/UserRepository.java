package com.bank.repository;

import java.util.List;
import java.util.Optional;

import com.bank.domain.AppUser;
import com.bank.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    long countByRole(Role role);

    List<AppUser> findAllByRoleOrderByFullNameAsc(Role role);
}
