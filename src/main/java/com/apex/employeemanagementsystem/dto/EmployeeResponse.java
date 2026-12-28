package com.apex.employeemanagementsystem.dto;

import com.apex.employeemanagementsystem.entity.EmployeeStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmployeeResponse {

    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private String department;
    private String designation;
    private BigDecimal salary;
    private LocalDate joiningDate;
    private EmployeeStatus status;
}
