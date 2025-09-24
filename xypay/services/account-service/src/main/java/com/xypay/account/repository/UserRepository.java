package com.xypay.account.repository;

import com.xypay.account.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByEmployeeId(String employeeId);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);

    List<User> findByDepartment(String department);

    List<User> findByBranchCode(String branchCode);

    List<User> findByActive(Boolean active);

    List<User> findByLocked(Boolean locked);

    @Query("SELECT u FROM User u WHERE u.roles LIKE %:role%")
    List<User> findByRole(@Param("role") String role);

    @Query("SELECT u FROM User u WHERE u.failedLoginAttempts >= :maxAttempts")
    List<User> findUsersWithFailedLoginAttempts(@Param("maxAttempts") Integer maxAttempts);

    @Query("SELECT u FROM User u WHERE u.passwordExpiryDate <= :expiryDate")
    List<User> findUsersWithExpiredPasswords(@Param("expiryDate") java.time.LocalDateTime expiryDate);

    @Query("SELECT u FROM User u WHERE u.lastLoginDate < :lastLoginDate")
    List<User> findInactiveUsers(@Param("lastLoginDate") java.time.LocalDateTime lastLoginDate);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.active = true")
    Long countActiveUsers();

    @Query("SELECT COUNT(u) FROM User u WHERE u.locked = true")
    Long countLockedUsers();

    @Query("SELECT u.department, COUNT(u) FROM User u GROUP BY u.department")
    List<Object[]> countUsersByDepartment();

    @Query("SELECT u.branchCode, COUNT(u) FROM User u GROUP BY u.branchCode")
    List<Object[]> countUsersByBranch();
}
