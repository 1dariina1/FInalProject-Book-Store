package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.persistence.Entity;

import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;


@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "employees")
@SuperBuilder
public class Employee extends User{

    private String phone;
    private LocalDate birthDate;

    public Employee(Long id, String email, String password, String name,
                    String phone, LocalDate birthDate, Role role) {
        super(id, email, password, name, role);
        this.phone = phone;
        this.birthDate = birthDate;
    }
}
