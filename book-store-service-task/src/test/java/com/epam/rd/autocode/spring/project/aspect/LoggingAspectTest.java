package com.epam.rd.autocode.spring.project.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggingAspectTest {

    private LoggingAspect aspect;

    @Mock private ProceedingJoinPoint proceedingJoinPoint;
    @Mock private JoinPoint joinPoint;
    @Mock private Signature signature;

    @BeforeEach
    void setUp() {
        aspect = new LoggingAspect();
    }

    @Test
    void pointcutMarkerMethods_areInvocable() {
        aspect.serviceMethods();
        aspect.controllerMethods();
    }

    @Test
    void logAround_logsAndReturnsResult() throws Throwable {
        when(proceedingJoinPoint.getTarget()).thenReturn("targetObject");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("someMethod");
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"arg1", 42});
        when(proceedingJoinPoint.proceed()).thenReturn("result");

        Object result = aspect.logAround(proceedingJoinPoint);

        assertEquals("result", result);
        verify(proceedingJoinPoint).proceed();
    }

    @Test
    void logAround_propagatesException() throws Throwable {
        when(proceedingJoinPoint.getTarget()).thenReturn("targetObject");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("failing");
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{});
        when(proceedingJoinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        assertThrows(IllegalStateException.class, () -> aspect.logAround(proceedingJoinPoint));
    }

    @Test
    void logException_logsThrowable() {
        when(joinPoint.getTarget()).thenReturn("targetObject");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("boomMethod");

        aspect.logException(joinPoint, new RuntimeException("failure message"));

        verify(joinPoint).getTarget();
    }
}
