package com.employee_stream.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.employee_stream.Entity.Employee;
import com.employee_stream.dto.EmployeeDTO;
import com.employee_stream.repository.EmployeeRepository;





@Service
public class EmployeeService {

	private final EmployeeRepository repository;

	@Autowired
	public EmployeeService(EmployeeRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public List<EmployeeDTO> getAll() {
		List<Employee> list = repository.findAll();
// map to DTO using streams
		return list.stream().map(this::toDto).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public Optional<EmployeeDTO> getById(Long id) {
		return repository.findById(id).map(this::toDto);
	}

	@Transactional
	public EmployeeDTO create(EmployeeDTO dto) {
		Employee e = new Employee(dto.getName(), dto.getEmail(), dto.getDepartment(),
				dto.getSalary() == null ? BigDecimal.ZERO : dto.getSalary());
		Employee saved = repository.save(e);
		return toDto(saved);
	}

	@Transactional
	public Optional<EmployeeDTO> update(Long id, EmployeeDTO dto) {
		return repository.findById(id).map(existing -> {
			existing.setName(dto.getName());
			existing.setEmail(dto.getEmail());
			existing.setDepartment(dto.getDepartment());
			existing.setSalary(dto.getSalary());
			return toDto(repository.save(existing));
		});
	}

@Transactional
public boolean delete(Long id) {
if (repository.existsById(id)) {
repository.deleteById(id);
}
return false;
}
//Example: search by department and apply stream transformations (filter, sort, limit)
	@Transactional(readOnly = true)
	public List<EmployeeDTO> searchByDepartment(String department, Integer limit) {
		List<Employee> list = repository.findByDepartment(department);
		return list.stream().sorted(Comparator.comparing(Employee::getSalary).reversed()) // highest salary first
				.limit(limit == null ? 10 : limit).map(this::toDto).collect(Collectors.toList());
	}

//Example: compute stats using streams
	@Transactional(readOnly = true)
	public Map<String, Object> departmentStats() {
		List<Employee> all = repository.findAll();

//group by department and compute average salary using streams
		Map<String, Double> avgSalaryByDept = all.stream().collect(Collectors.groupingBy(Employee::getDepartment,
				Collectors.averagingDouble(e -> e.getSalary().doubleValue())));

//count per department
		Map<String, Long> countByDept = all.stream()
				.collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));

//top earner per department
		Map<String, Optional<EmployeeDTO>> topEarnerByDept = all.stream()
				.collect(Collectors.groupingBy(Employee::getDepartment,
						Collectors.maxBy(Comparator.comparing(Employee::getSalary))))
				.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().map(this::toDto)));

		Map<String, Object> result = new HashMap<>();
		result.put("averageSalaryByDepartment", avgSalaryByDept);
		result.put("countByDepartment", countByDept);
		result.put("topEarnerByDepartment", topEarnerByDept);
		return result;
	}

//Pagination example (JPA does pagination, but we can transform page content with streams)
	@Transactional(readOnly = true)
	public List<EmployeeDTO> getPage(int page, int size) {
		Page<Employee> p = repository.findAll(PageRequest.of(page, size));
		return p.getContent().stream().map(this::toDto).collect(Collectors.toList());
	}

//utility mapper
	private EmployeeDTO toDto(Employee e) {
		return new EmployeeDTO(e.getId(), e.getName(), e.getEmail(), e.getDepartment(), e.getSalary());
	}
}
