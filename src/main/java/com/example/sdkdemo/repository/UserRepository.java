package com.example.sdkdemo.repository;

import com.example.sdkdemo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(String role);
    
    boolean existsByEmail(String email);

    @Query(value = "SELECT * FROM users WHERE department = :department", nativeQuery = true)
    List<User> findUsersByDepartmentNative(@Param("department") String department);

    Optional<User> findByDepartment(String department);

    @Query(value = "SELECT * FROM users WHERE user_role = :role", nativeQuery = true)
    List<User> findUsersForRoleAudit(@Param("role") String role);

    Optional<User> findByDepartmentAndActive(String department, Boolean active);

    @Query(value = "SELECT * FROM users WHERE department = :department AND active = true", nativeQuery = true)
    List<User> findActiveDepartmentMembers(@Param("department") String department);

    /**
     * Efficiently search users by multiple criteria using a native query.
     * Avoids loading all users into memory (fixes N+1/pagination issue).
     *
     * @param name filter by name (case-insensitive contains)
     * @param email filter by email (case-insensitive contains)
     * @param role filter by role (case-insensitive equals)
     * @param department filter by department (case-insensitive contains)
     * @param active filter by active status
     * @return filtered list of users
     */
    @Query("SELECT u FROM User u " +
           "WHERE (:name IS NULL OR LOWER(u.name) LIKE LOWER(:name)) " +
           "AND (:email IS NULL OR LOWER(u.email) LIKE LOWER(:email)) " +
           "AND (:role IS NULL OR LOWER(u.role) = LOWER(:role)) " +
           "AND (:department IS NULL OR LOWER(u.department) LIKE LOWER(:department)) " +
           "AND (:active IS NULL OR u.active = :active)")
    List<User> searchUsers(
            @Param("name") String name,
            @Param("email") String email,
            @Param("role") String role,
            @Param("department") String department,
            @Param("active") Boolean active);
}
