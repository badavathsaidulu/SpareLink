package com.sparelink.repository;

import com.sparelink.model.Role;
import com.sparelink.model.User;
import com.sparelink.model.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByMobileNumber(String mobileNumber);
    boolean existsByMobileNumber(String mobileNumber);
    List<User> findByRole(Role role);
    List<User> findByVerificationStatus(VerificationStatus status);
}
