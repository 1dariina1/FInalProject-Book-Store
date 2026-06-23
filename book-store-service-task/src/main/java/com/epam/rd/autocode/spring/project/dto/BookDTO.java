package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    @NotBlank(message = "{validation.book.name.required}")
    private String name;

    @NotBlank(message = "{validation.book.genre.required}")
    private String genre;

    @NotNull(message = "{validation.book.ageGroup.required}")
    private AgeGroup ageGroup;

    @NotNull(message = "{validation.book.price.required}")
    @Positive(message = "{validation.book.price.positive}")
    private BigDecimal price;

    @NotNull(message = "{validation.book.publicationDate.required}")
    private LocalDate publicationDate;

    @NotBlank(message = "{validation.book.author.required}")
    private String author;

    @NotNull(message = "{validation.book.pages.required}")
    @Positive(message = "{validation.book.pages.positive}")
    private Integer pages;

    private String characteristics;
    private String description;

    @NotNull(message = "{validation.book.language.required}")
    private Language language;
}
