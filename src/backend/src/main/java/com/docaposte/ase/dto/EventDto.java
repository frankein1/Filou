// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.csv.dto.DateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DateRange(startDate = "startDate", endDate = "endDate")
public class EventDto {

    @NotBlank(message = "Name cannot be null or empty")
    @Size(max = 50, message = "Name cannot be longer than 50 characters")
    private String name;

    @NotNull(message = "Category ID cannot be null or empty")
    private Long categoryId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")  // Date format pattern for binding
    @NotNull(message = "Start date cannot be null or empty")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")  // Date format pattern for binding
    private LocalDate endDate;

    @Size(max = 255, message = "Place cannot be longer than 255 characters")
    private String place;

    @Size(max = 255, message = "Link URL cannot be longer than 255 characters")
    private String linkUrl;

    @Size(max = 65535, message = "Comment cannot be longer than 65535 characters")
    private String comment;

    @NotNull(message = "Mandatory cannot be null")
    private Boolean mandatory;

    @NotBlank(message = "Type cannot be null or empty")
    private String type;


}
