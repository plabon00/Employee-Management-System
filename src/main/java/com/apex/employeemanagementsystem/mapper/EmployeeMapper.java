package com.apex.employeemanagementsystem.mapper;

import com.apex.employeemanagementsystem.dto.EmployeeRequest;
import com.apex.employeemanagementsystem.dto.EmployeeResponse;
import com.apex.employeemanagementsystem.entity.Employee;
import com.apex.employeemanagementsystem.entity.EmployeeStatus;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between {@link Employee} entities and request/response DTOs.
 */
public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    // Request DTO -> new Employee entity
    public static Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        updateEntity(request, employee);
        return employee;
    }

    // Request DTO -> existing Employee entity
    public static void updateEntity(EmployeeRequest request, Employee employee) {
        String email = request.getEmail().trim().toLowerCase();
        String mobile = request.getMobileNumber().trim();
        employee.setName(HtmlUtils.htmlEscape(request.getName().trim()));
        employee.setEmail(HtmlUtils.htmlEscape(email));
        employee.setMobileNumber(mobile);
        employee.setDepartment(HtmlUtils.htmlEscape(request.getDepartment().trim()));
        employee.setDesignation(HtmlUtils.htmlEscape(request.getDesignation().trim()));
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setStatus(request.getStatus() != null ? request.getStatus() : EmployeeStatus.ACTIVE);
    }

    // Employee entity -> Response DTO
    public static EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setMobileNumber(employee.getMobileNumber());
        response.setDepartment(employee.getDepartment());
        response.setDesignation(employee.getDesignation());
        response.setSalary(employee.getSalary());
        response.setJoiningDate(employee.getJoiningDate());
        response.setStatus(employee.getStatus());
        return response;
    }

    // List of Employee entities -> List of Response DTOs
    public static List<EmployeeResponse> toResponseList(List<Employee> employees) {
        List<EmployeeResponse> responses = new ArrayList<>();
        for (Employee employee : employees) {
            responses.add(toResponse(employee));
        }
        return responses;
    }
}
