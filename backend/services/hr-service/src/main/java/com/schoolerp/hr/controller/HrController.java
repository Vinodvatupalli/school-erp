package com.schoolerp.hr.controller;

import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.hr.domain.Employee;
import com.schoolerp.hr.domain.LeaveRequest;
import com.schoolerp.hr.repository.EmployeeRepository;
import com.schoolerp.hr.repository.LeaveRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class HrController {

    public record CreateEmployeeRequest(@NotNull UUID schoolId, @NotBlank String fullName, @NotBlank String designation, @NotNull BigDecimal baseSalary) {}
    public record CreateLeaveRequest(@NotNull UUID schoolId, @NotNull UUID employeeId, @NotNull LocalDate fromDate, @NotNull LocalDate toDate, String reason) {}
    public record PayrollRunRequest(@NotNull UUID schoolId, @NotBlank String month) {}

    private final EmployeeRepository employees;
    private final LeaveRepository leaves;
    private final SchoolAccess access;

    public HrController(EmployeeRepository employees, LeaveRepository leaves, SchoolAccess access) {
        this.employees = employees;
        this.leaves = leaves;
        this.access = access;
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole('HR','SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<Employee> listEmployees() {
        return employees.findByTenantIdOrderByFullNameAsc(TenantContext.require());
    }

    @PostMapping("/employees")
    @PreAuthorize("hasAnyRole('HR','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Employee createEmployee(@Valid @RequestBody CreateEmployeeRequest req) {
        access.require(req.schoolId());
        return employees.save(new Employee(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.fullName(), req.designation(), req.baseSalary()));
    }

    @PostMapping("/leaves")
    @PreAuthorize("hasAnyRole('HR','TEACHER','DRIVER','LIBRARIAN','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public LeaveRequest submitLeave(@Valid @RequestBody CreateLeaveRequest req) {
        access.require(req.schoolId());
        return leaves.save(new LeaveRequest(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.employeeId(), req.fromDate(), req.toDate(), req.reason()));
    }

    @PostMapping("/payroll-runs")
    @PreAuthorize("hasAnyRole('HR','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @Transactional
    public Map<String, Object> runPayroll(@Valid @RequestBody PayrollRunRequest req) {
        access.require(req.schoolId());
        var all = employees.findByTenantIdOrderByFullNameAsc(TenantContext.require());
        BigDecimal total = all.stream().map(Employee::getBaseSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("month", req.month(), "employeesProcessed", all.size(), "totalNetPay", total);
    }
}
