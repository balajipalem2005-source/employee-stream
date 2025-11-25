package com.employee_stream.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;

public class EmployeeDTO {
	private Long id;
	private String name;
	private String email;
	@NotBlank(message = "Department is required")
	private String department;
	private BigDecimal salary;

	public EmployeeDTO() {
	}

	public EmployeeDTO(Long id, String name, String email, String department, BigDecimal salary) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.department = department;
		this.salary = salary;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public BigDecimal getSalary() {
		return salary;
	}

	public void setSalary(BigDecimal salary) {
		this.salary = salary;
	}
	
	
}
