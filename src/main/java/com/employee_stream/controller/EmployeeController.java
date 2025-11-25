package com.employee_stream.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee_stream.dto.EmployeeDTO;
import com.employee_stream.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees API", description = "Operations related to Employee Management")
public class EmployeeController {

	private final EmployeeService service;

	public EmployeeController(EmployeeService service) {
		this.service = service;
	}

	@Operation(summary = "Get all employees")
	@GetMapping
	public ResponseEntity<List<EmployeeDTO>> getAll() {
		return ResponseEntity.ok(service.getAll());
	}

	@Operation(summary = "Get employee by ID")
	@ApiResponse(responseCode = "200", description = "Employee found", content = @Content(schema = @Schema(implementation = EmployeeDTO.class)))
	@ApiResponse(responseCode = "404", description = "Employee not found")
	@GetMapping("/{id}")
	public ResponseEntity<EmployeeDTO> getById(@Parameter(description = "Employee ID") @PathVariable Long id) {

		return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@Operation(summary = "Create a new employee")
	@PostMapping
	public ResponseEntity<EmployeeDTO> create(@Valid @RequestBody EmployeeDTO dto) {
		EmployeeDTO created = service.create(dto);
		return ResponseEntity.status(201).body(created);
	}

	@Operation(summary = "Update existing employee")
	@PutMapping("/{id}")
	public ResponseEntity<EmployeeDTO> update(@Parameter(description = "Employee ID") @PathVariable Long id,
			@RequestBody EmployeeDTO dto) {

		return service.update(id, dto).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@Operation(summary = "Delete employee by ID")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@Parameter(description = "Employee ID") @PathVariable Long id) {

		boolean deleted = service.delete(id);
		return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	@Operation(summary = "Search employees by department")
	@GetMapping("/search")
	public ResponseEntity<List<EmployeeDTO>> searchByDept(
			@Parameter(description = "Department name") @RequestParam String dept,
			@Parameter(description = "Optional record limit") @RequestParam(required = false) Integer limit) {

		return ResponseEntity.ok(service.searchByDepartment(dept, limit));
	}

	@Operation(summary = "Get employee department stats")
	@GetMapping("/stats")
	public ResponseEntity<Map<String, Object>> stats() {
		return ResponseEntity.ok(service.departmentStats());
	}

	@Operation(summary = "Get employees with pagination")
	@GetMapping("/page")
	public ResponseEntity<List<EmployeeDTO>> page(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		return ResponseEntity.ok(service.getPage(page, size));
	}
}
