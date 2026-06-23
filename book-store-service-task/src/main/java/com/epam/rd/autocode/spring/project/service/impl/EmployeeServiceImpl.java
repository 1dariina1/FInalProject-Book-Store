package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.EmployeeHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
               .stream()
               .map(e->modelMapper.map(e,EmployeeDTO.class))
               .toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.getEmployeeByEmail(email)
                .orElseThrow(()-> new NotFoundException("Employee not found"));
        return modelMapper.map(employee, EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {
        Employee employeeExisting = employeeRepository.getEmployeeByEmail(email)
                .orElseThrow(()-> new NotFoundException("Employee not found"));

        employeeExisting.setEmail(employee.getEmail());

        if(employee.getPassword()!=null && !employee.getPassword().isBlank()){
            employeeExisting.setPassword(passwordEncoder.encode(employee.getPassword()));
        }
        employeeExisting.setPhone(employee.getPhone());
        employeeExisting.setBirthDate(employee.getBirthDate());
        employeeExisting.setName(employee.getName());

        Employee saved = employeeRepository.save(employeeExisting);
        return modelMapper.map(saved, EmployeeDTO.class);
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email, boolean force) {
        Employee employee = employeeRepository.getEmployeeByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + email));

        List<Order> orders = orderRepository.getOrdersByEmployeeEmail(email);
        if (!orders.isEmpty() && !force) {
            List<Map<String, Object>> deps = orders.stream().map(o -> {
                Map<String, Object> m = new java.util.HashMap<>();
                m.put("orderId", o.getId());
                m.put("orderDate", o.getOrderDate() != null ? o.getOrderDate().toString() : "");
                m.put("clientEmail", o.getClient() != null ? o.getClient().getEmail() : "");
                return m;
            }).toList();
            throw new EmployeeHasDependenciesException("Employee is referenced in orders", deps);
        }

        orders.forEach(o -> { o.setEmployee(null); orderRepository.save(o); });
        employeeRepository.delete(employee);
    }

    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employee) {

        if(employeeRepository.getEmployeeByEmail(employee.getEmail()).isPresent()){
            throw new AlreadyExistException("Employee is already exist " + employee.getEmail());
        }

        if (employee.getPassword() == null || employee.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (!employee.getPassword().matches(PASSWORD_PATTERN)) {
            throw new IllegalArgumentException("Password does not meet complexity requirements");
        }

        Employee newEmployee = modelMapper.map(employee, Employee.class);
        newEmployee.setPassword(passwordEncoder.encode(employee.getPassword()));
        newEmployee.setRole(Role.EMPLOYEE);
        Employee saved = employeeRepository.save(newEmployee);

        return modelMapper.map(saved, EmployeeDTO.class);
    }
}
