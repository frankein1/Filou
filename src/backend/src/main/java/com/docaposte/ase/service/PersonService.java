// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import org.springframework.stereotype.Service;

import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.util.CommonUtils;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class PersonService {

    private final PersonRepository personRepository;

    public Person createChildPerson(ChildCsvDto data, Department department) {
        Person person = new Person();
        person.updateFromCsv(data);
        person.setDepartment(department);
        return personRepository.save(person);
    }

    public Person createProfessionalPerson(ProfessionalCsvDto data, Department department) {
        if (org.apache.commons.lang3.StringUtils.isNotBlank(data.getEmail())) {
            CommonUtils.checkEmailAllowList(data.getEmail(), department.toDto());
        }
        Person person = new Person();
        person.updateFromCsv(data);
        person.setDepartment(department);
        return personRepository.save(person);
    }

    public Person createFamilyPerson(FamilyCsvDto data, Department department) {
        CommonUtils.checkEmailAllowList(data.getEmail(), department.toDto());
        Person person = new Person();
        person.updateFromCsv(data);
        person.setEmail(data.getEmail());
        person.setDepartment(department);
        return personRepository.save(person);
    }

    public Person findByEmail(String email) {
        return personRepository.findByEmail(email);
    }
}
