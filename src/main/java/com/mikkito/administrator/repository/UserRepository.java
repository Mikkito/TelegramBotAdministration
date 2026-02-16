package com.mikkito.administrator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.entity.UserRole;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

	Optional<User> findByEmail(String email);

    Optional<User> findByTgId(Long tgId);

    Optional<User> findByPhoneNumber(String phoneNumber);

    @Query("""
        SELECT u FROM User u
        WHERE (:email IS NOT NULL AND u.email = :email)
           OR (:tgId IS NOT NULL AND u.tgId = :tgId)
           OR (:phone IS NOT NULL AND u.phoneNumber = :phone)
    """)
    Optional<User> findDuplicate(
            String email,
            Long tgId,
            String phone
    );
    
    Optional<User> findByTgName(String tgName);
    
    List<User> findByDirectionId(UUID directionId);
    List<User> findByRole(UserRole role);
    List<User> findByCuratorId(UUID curatorId);
    List<User> findByHackathonId(UUID hackatonId);
}