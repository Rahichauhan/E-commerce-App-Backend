package com.ecommerce.UserManagementService.repository;

import com.ecommerce.UserManagementService.model.RefreshToken;
import com.ecommerce.UserManagementService.model.Users;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Transactional
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    public RefreshToken findByToken(UUID token);

   // @Query("select r from RefreshToken r where user = :u")
    public RefreshToken findByUser( Users user);

}
