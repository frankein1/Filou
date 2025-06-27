// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Event;

public interface EventRepository extends JpaRepository<Event, Long> {


    Event findByName(String name);

    Optional<Event> findByEventId(Long eventId);

    List<Event> findAllByChild(Child child);

    List<Event> findAllByChildAndStartDateGreaterThanEqual(Child child, LocalDate startDate);

    List<Event> findAllByChildAndEndDateLessThanEqual(Child child, LocalDate endDate);

    List<Event> findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(Child child,LocalDate startDate ,LocalDate endDate);

    void delete(Event event);

    void deleteAllByChildChildId(Long childId);
}
