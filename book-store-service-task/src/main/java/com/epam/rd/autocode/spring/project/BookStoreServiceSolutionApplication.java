package com.epam.rd.autocode.spring.project;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.service.impl.ClientServiceImpl;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.time.LocalDate;

@SpringBootApplication
@RequiredArgsConstructor
public class BookStoreServiceSolutionApplication {

    private static final ModelMapper modelMapper = new ModelMapper();

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(BookStoreServiceSolutionApplication.class, args);

    }
}
