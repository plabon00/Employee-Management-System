package com.apex.employeemanagementsystem.service;

import com.apex.employeemanagementsystem.dto.EmployeeRequest;
import com.apex.employeemanagementsystem.dto.EmployeeResponse;
import com.apex.employeemanagementsystem.entity.Employee;
import com.apex.employeemanagementsystem.entity.EmployeeStatus;
import com.apex.employeemanagementsystem.exception.DuplicateResourceException;
import com.apex.employeemanagementsystem.exception.ResourceNotFoundException;
import com.apex.employeemanagementsystem.mapper.EmployeeMapper;
import com.apex.employeemanagementsystem.repository.EmployeeRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

//    public EmployeeService(EmployeeRepository employeeRepository) {
//        this.employeeRepository = employeeRepository;
//    }


    //Create Employee
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String mobile = request.getMobileNumber().trim();

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Employee already exists with email: " + email);
        }
        if (employeeRepository.existsByMobileNumber(mobile)) {
            throw new DuplicateResourceException("Employee already exists with mobile number: " + mobile);
        }

        return EmployeeMapper.toResponse(employeeRepository.save(EmployeeMapper.toEntity(request)));
    }



    //Get All Employee (with pagination & sorting)
    public Page<EmployeeResponse> getAllEmployees(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return employeeRepository.findByDeletedFalse(pageable)
                .map(EmployeeMapper::toResponse);
    }

    // By ID
    public EmployeeResponse getEmployeeById(Long id) {
        return EmployeeMapper.toResponse(employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id)));
    }

    //Update Employee
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee existingEmployee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        String email = request.getEmail().trim().toLowerCase();
        String mobile = request.getMobileNumber().trim();

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Employee already exists with email: " + email);
        }
        if (employeeRepository.existsByMobileNumberAndIdNot(mobile, id)) {
            throw new DuplicateResourceException("Employee already exists with mobile number: " + mobile);
        }

        EmployeeMapper.updateEntity(request, existingEmployee);

        return EmployeeMapper.toResponse(employeeRepository.save(existingEmployee));
    }


    // Soft delete Employee
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employee.setDeleted(true);
        employeeRepository.save(employee);
    }

    // by name & Department
    public List<EmployeeResponse> searchEmployees(String name, String department) {
        boolean hasName = name != null && !name.trim().isEmpty();
        boolean hasDepartment = department != null && !department.trim().isEmpty();

        List<Employee> employees;
        if (hasName && hasDepartment) {
            employees = employeeRepository.findByNameContainingIgnoreCaseAndDepartmentIgnoreCaseAndDeletedFalse(
                    name.trim(), department.trim());
        } else if (hasName) {
            employees = employeeRepository.findByNameContainingIgnoreCaseAndDeletedFalse(name.trim());
        } else if (hasDepartment) {
            employees = employeeRepository.findByDepartmentIgnoreCaseAndDeletedFalse(department.trim());
        } else {
            employees = employeeRepository.findByDeletedFalse();
        }
        return EmployeeMapper.toResponseList(employees);
    }

    // get employee dep. wise
    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return EmployeeMapper.toResponseList(
                employeeRepository.findByDepartmentIgnoreCaseAndDeletedFalse(department.trim()));
    }

    // get employee status wise
    public List<EmployeeResponse> getEmployeesByStatus(EmployeeStatus status) {
        return EmployeeMapper.toResponseList(employeeRepository.findByStatusAndDeletedFalse(status));
    }
}
