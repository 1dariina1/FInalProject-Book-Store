package com.epam.rd.autocode.spring.project.model.enums;

public enum Role {
    EMPLOYEE("EMPLOYEE"),
    CUSTOMER("CUSTOMER"),
    ADMIN("ADMIN");


    private String name;

     Role(String name) {
         this.name=name;
    }

    public String getName() {
        return name;
    }
}
