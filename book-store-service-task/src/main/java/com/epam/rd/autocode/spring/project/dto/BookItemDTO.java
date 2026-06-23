package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookItemDTO {

    @NotBlank(message = "{validation.bookName.required}")
    private String bookName;

    @NotNull(message = "{validation.quantity.required}")
    @Positive(message = "{validation.quantity.positive}")
    private Integer quantity;
}
