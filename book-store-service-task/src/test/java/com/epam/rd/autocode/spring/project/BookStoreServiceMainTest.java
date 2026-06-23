package com.epam.rd.autocode.spring.project;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class BookStoreServiceMainTest {

    @Test
    void main_invokesSpringApplicationRun() {
        String[] args = {};
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(eq(BookStoreServiceSolutionApplication.class), any(String[].class)))
                    .thenReturn(mock(ConfigurableApplicationContext.class));

            BookStoreServiceSolutionApplication.main(args);

            mocked.verify(() -> SpringApplication.run(BookStoreServiceSolutionApplication.class, args));
        }
    }
}
