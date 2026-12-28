package com.apex.employeemanagementsystem.repository;

import com.apex.employeemanagementsystem.entity.Employee;
import com.apex.employeemanagementsystem.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.email = :email")
    boolean existsByEmailIgnoreCase(String email);

    // @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.email = :email AND e.id != :id")
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.mobileNumber = :mobileNumber")
    boolean existsByMobileNumber(String mobileNumber);

    // @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.mobileNumber = :mobileNumber AND e.id != :id")
    boolean existsByMobileNumberAndIdNot(String mobileNumber, Long id);

    // @Query("SELECT e FROM Employee e WHERE e.deleted = false")
    List<Employee> findByDeletedFalse();

    // @Query("SELECT e FROM Employee e WHERE e.deleted = false")
    Page<Employee> findByDeletedFalse(Pageable pageable);

    // @Query("SELECT e FROM Employee e WHERE e.id = :id AND e.deleted = false")
    Optional<Employee> findByIdAndDeletedFalse(Long id);

    // @Query("SELECT e FROM Employee e WHERE e.name LIKE %:name% AND e.deleted = false")
    List<Employee> findByNameContainingIgnoreCaseAndDeletedFalse(String name);

    // @Query("SELECT e FROM Employee e WHERE e.department = :department AND e.deleted = false")
    List<Employee> findByDepartmentIgnoreCaseAndDeletedFalse(String department);

    // @Query("SELECT e FROM Employee e WHERE e.status = :status AND e.deleted = false")
    List<Employee> findByStatusAndDeletedFalse(EmployeeStatus status);

    // @Query("SELECT e FROM Employee e WHERE e.name LIKE %:name% AND e.department = :department AND e.deleted = false")
    List<Employee> findByNameContainingIgnoreCaseAndDepartmentIgnoreCaseAndDeletedFalse(String name, String department);
}
