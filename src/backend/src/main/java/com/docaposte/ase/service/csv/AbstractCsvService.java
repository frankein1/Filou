// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.exception.EmailAlreadyUsedException;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.service.PersonService;
import com.docaposte.ase.service.UserService;
import com.docaposte.ase.util.CommonUtils;

import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@SuperBuilder
public abstract class AbstractCsvService {

    protected final PersonService personService;
    protected final PersonRepository personRepository;
    protected final TransactionTemplate transactionTemplate;
    protected final UserService userService;

    private EmailValidator emailValidator = EmailValidator.getInstance();

    protected boolean emailAlreadyExists(String email, Person person, Long lineNumber, ReportCsvDto report) {
        if (StringUtils.isEmpty(email)) {
            return false;
        }
        Person personFound = personRepository.findByEmail(email);
        if (personFound == null || personFound.getId().equals(person.getId())) {
            return false;
        }
        String errorMessage = String.
                format("User already exists with this email %s", email);
        report.getErrors().add(ErrorLineCsvDto.builder()
                .details(List.of(errorMessage))
                .line(lineNumber)
                .build());
        return true;
    }

    protected void checkEmailAlreadyExists(String email, Department department) throws EmailAlreadyUsedException {
        checkEmailAlreadyExists(email, null, department);
    }

    protected void checkEmailAlreadyExists(String email, Person person, Department department) throws EmailAlreadyUsedException {
        CommonUtils.checkEmailAllowList(email, department.toDto());
        if (StringUtils.isBlank(email)) {
            return;
        }
        Person personFound = personRepository.findByEmail(email);
        if (personFound == null || (person != null && personFound.getId().equals(person.getId()))) {
            return;
        }
        throw new EmailAlreadyUsedException(email);
    }

    protected <T> List<String> getDuplicatesList(List<T> objects, Function<T, String> idExtractor) {
        List<String> duplicates = new ArrayList<>();
        Map<String, Integer> idOccurrences = new HashMap<>();
        for (T item : objects) {
            String id = idExtractor.apply(item);
            if (StringUtils.isNotBlank(id)) {
                idOccurrences.put(id, idOccurrences.getOrDefault(id, 0) + 1);
                if (idOccurrences.get(id) == 2) {
                    duplicates.add(id);
                }
            }
        }
        return duplicates;
    }

    protected <T> boolean isDuplicate(String fieldName, List<String> occurrences, LineNumberDto<T> data,
            ReportCsvDto report, Function<T, String> idExtractor) {
        String id = idExtractor.apply(data.getData());
        if (occurrences.contains(id)) {
            log.warn("Multiple occurence of {} at line {}", fieldName, data.getLineNumber());
            String message = String.format("Multiple occurence in the file of the field %s : %s," +
                    " the lines are not taken into account.", fieldName, id);
            report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(message)).line(data.getLineNumber()).build());
            return true;
        }
        return false;
    }

    protected boolean isEmailValid(String email,  boolean acceptEmpty, ReportCsvDto report, Long lineNumber) {
        if ((StringUtils.isBlank(email) && acceptEmpty) || emailValidator.isValid(email)) {
            return true;
        } else {
            log.warn("Email is not valid at line {}", lineNumber);
            String message = String.format("Email is not valid : %s", email);
            report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(message)).line(lineNumber).build());
            return false;
        }
    }
}
