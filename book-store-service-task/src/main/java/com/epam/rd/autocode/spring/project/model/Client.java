package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "clients")
public class Client extends User{
    private BigDecimal balance;
    private boolean blocked;

    public Client(Long id, String email, String password, String name, BigDecimal balance, Role role) {
        super(id, email, password, name, role);
        this.balance = balance;
    }
}
