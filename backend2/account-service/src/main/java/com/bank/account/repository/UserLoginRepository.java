package com.bank.account.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.account.entity.UserLogin;

@Repository
public interface UserLoginRepository extends JpaRepository<UserLogin, Long> {
    Optional<UserLogin> findByEmail(String email);
    Optional<UserLogin> findByCustomerReferenceId(String customerReferenceId);
    void deleteByCustomerReferenceId(String customerReferenceId);
}
