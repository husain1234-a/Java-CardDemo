package com.carddemo.repository;

import com.carddemo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 * Replaces USRSEC VSAM file access from mainframe
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by user ID
     * Equivalent to VSAM KSDS key lookup in COSGN00C
     */
    Optional<User> findByUserId(String userId);

    /**
     * Find user by user ID and password
     * Used for authentication in signon process
     */
    @Query("SELECT u FROM User u WHERE u.userId = :userId AND u.password = :password")
    Optional<User> findByUserIdAndPassword(@Param("userId") String userId, @Param("password") String password);

    /**
     * Find all admin users
     */
    @Query("SELECT u FROM User u WHERE u.userType = 'A'")
    List<User> findAdminUsers();

    /**
     * Find all regular users
     */
    @Query("SELECT u FROM User u WHERE u.userType = 'U'")
    List<User> findRegularUsers();

    /**
     * Check if user exists
     */
    boolean existsByUserId(String userId);
    
    /**
     * Find users with pagination starting from a specific user ID
     */
    @Query("SELECT u FROM User u WHERE u.userId >= :startId ORDER BY u.userId")
    org.springframework.data.domain.Page<User> findUsersFromId(@Param("startId") String startId, org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find all users with pagination ordered by user ID
     */
    @Query("SELECT u FROM User u ORDER BY u.userId")
    org.springframework.data.domain.Page<User> findAllUsersOrdered(org.springframework.data.domain.Pageable pageable);
}