// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.User;
import com.docaposte.ase.entity.forms.Form;

public interface FormRepository extends JpaRepository<Form, Long> {

    Form getFormById(Long id);

    List<Form> getByUser(User user);

    void deleteAllByUser(User user);
}
