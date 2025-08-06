package com.ecommerce.UserManagementService.repository;

import com.ecommerce.UserManagementService.model.Role;
import com.ecommerce.UserManagementService.model.Users;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Transactional
@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {
    Users findByEmail(String email);
    Users findByPhone(Long phone);

    @Query("Select role from Users u where email = :e")
    public Role getRoleFromEmail(@Param("e") String email);

    @Modifying(clearAutomatically = true)
    @Query("Update Users u set u.firstName = :fname where u.email = :e ")
    public int updateFirstName(@Param("e") String email, @Param("fname") String fname);

    @Modifying(clearAutomatically = true)
    @Query("Update Users u set u.lastName = :lname where u.email = :e ")
    public int updateLastName(@Param("e") String email, @Param("lname") String lname);

    @Modifying(clearAutomatically = true)
    @Query("Update Users u set u.phone = :phone where u.email = :e ")
    public int updatePhone(@Param("e") String email, @Param("phone") Long phone);

    @Modifying(clearAutomatically = true)
    @Query("Update Users u set u.password = :pass where u.email = :e ")
    public int updatePassword(@Param("e") String email, @Param("pass") String password);
}
