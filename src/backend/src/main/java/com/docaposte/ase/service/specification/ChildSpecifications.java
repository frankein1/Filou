// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.specification;

import org.springframework.data.jpa.domain.Specification;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class ChildSpecifications {

    public static Specification<Child> hasFirstNameOrLastNameLike(String searchTerm) {
        return (root, query, cb) -> {
            Join<Child, Person> personJoin = root.join("person");

            String likeTerm = "%" + searchTerm.toLowerCase() + "%";

            Predicate firstNameLike = cb.like(cb.lower(personJoin.get("firstName")), likeTerm);
            Predicate lastNameLike = cb.like(cb.lower(personJoin.get("lastName")), likeTerm);

            return cb.or(firstNameLike, lastNameLike);
        };
    }

    public static Specification<Child> hasDepartmentCode(String departmentCode) {
        return (root, query, cb) -> {
            Join<Child, Department> departmentJoin = root.join("department");
            return cb.equal(departmentJoin.get("code"), departmentCode);
        };
    }

    public static Specification<Child> isLinkedToProfessional(Long professionalId) {
        return (root, query, cb) -> {
            query.distinct(true);

            Root<ChildProfessional> cpRoot = query.from(ChildProfessional.class);

            Predicate childMatch = cb.equal(cpRoot.get("child"), root);
            Predicate professionalMatch = cb.equal(cpRoot.get("professional").get("id"), professionalId);

            return cb.and(childMatch, professionalMatch);
        };
    }
}

