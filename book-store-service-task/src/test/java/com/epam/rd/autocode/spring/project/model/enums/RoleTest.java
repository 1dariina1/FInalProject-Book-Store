package com.epam.rd.autocode.spring.project.model.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoleTest {

    @Test
    void getName_returnsConfiguredName() {
        assertEquals("EMPLOYEE", Role.EMPLOYEE.getName());
        assertEquals("CUSTOMER", Role.CUSTOMER.getName());
        assertEquals("ADMIN", Role.ADMIN.getName());
    }

    @Test
    void valuesAndValueOf_work() {
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(3, Role.values().length);
    }

    @Test
    void ageGroup_valuesAndValueOf() {
        assertEquals(4, AgeGroup.values().length);
        assertEquals(AgeGroup.CHILD,  AgeGroup.valueOf("CHILD"));
        assertEquals(AgeGroup.TEEN,   AgeGroup.valueOf("TEEN"));
        assertEquals(AgeGroup.ADULT,  AgeGroup.valueOf("ADULT"));
        assertEquals(AgeGroup.OTHER,  AgeGroup.valueOf("OTHER"));
    }

    @Test
    void language_valuesAndValueOf() {
        assertEquals(7, Language.values().length);
        assertEquals(Language.ENGLISH,    Language.valueOf("ENGLISH"));
        assertEquals(Language.SPANISH,    Language.valueOf("SPANISH"));
        assertEquals(Language.FRENCH,     Language.valueOf("FRENCH"));
        assertEquals(Language.GERMAN,     Language.valueOf("GERMAN"));
        assertEquals(Language.JAPANESE,   Language.valueOf("JAPANESE"));
        assertEquals(Language.UKRAINIAN,  Language.valueOf("UKRAINIAN"));
        assertEquals(Language.OTHER,      Language.valueOf("OTHER"));
    }
}
