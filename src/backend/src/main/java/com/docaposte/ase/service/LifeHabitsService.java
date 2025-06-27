// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.lifehabits.HabitsDto;
import com.docaposte.ase.dto.lifehabits.HygieneDto;
import com.docaposte.ase.dto.lifehabits.MealDto;
import com.docaposte.ase.dto.lifehabits.SleepDto;
import com.docaposte.ase.entity.LifeHabits;
import com.docaposte.ase.enums.EnumPermission;
import com.docaposte.ase.repository.LifeHabitsRepository;
import com.docaposte.ase.util.PermissionUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class LifeHabitsService {

    private final LifeHabitsRepository lifeHabitsRepository;

    public LifeHabits findByChildId(Long childId) {
        return lifeHabitsRepository.findByChildId(childId);
    }

    public HabitsDto updateSleepData(HabitsDto habitsDto) {
        log.info("Updating sleep data for child with id: {}", habitsDto.getChildId());

        LifeHabits lifeHabits = lifeHabitsRepository.findByChildId(habitsDto.getChildId());
        HabitsDto habits;
        if (lifeHabits != null && lifeHabits.getHabitsData() != null) {
            habits = lifeHabits.getHabitsData();
        } else {

            habits = new HabitsDto();
            lifeHabits = lifeHabits != null ? lifeHabits : new LifeHabits();
            lifeHabits.setChildId(habitsDto.getChildId());
        }

        // Ensure non-null SleepDto, HygieneDto, and MealDto instances
        SleepDto dto = habits.getSleep() != null ? habits.getSleep() : new SleepDto();
        HygieneDto hygieneDto = habits.getHygiene() != null ? habits.getHygiene() : null;
        MealDto mealDto = habits.getMeal() != null ? habits.getMeal() : null;

        // Update SleepDto fields
        dto.setMorningRitual(habitsDto.getSleep().getMorningRitual());
        dto.setBedTimeRitual(habitsDto.getSleep().getBedTimeRitual());
        dto.setLastEdit(habitsDto.getSleep().getLastEdit());

        // Update the HabitsDto with new values
        habits.setSleep(dto);
        habits.setHygiene(hygieneDto);
        habits.setMeal(mealDto);
        habits.setChildId(habitsDto.getChildId());

        // Serialize and save updated data
        lifeHabits.setHabitsData(habits);
        lifeHabitsRepository.save(lifeHabits);

        return habits;
    }

    public HabitsDto updateHygieneData(HabitsDto habitsDto) {
        log.info("Updating hygiene data for child with id: {}", habitsDto.getChildId());

        LifeHabits lifeHabits = lifeHabitsRepository.findByChildId(habitsDto.getChildId());
        HabitsDto habits;

        // If LifeHabits data exists, deserialize it into HabitsDto
        if (lifeHabits != null && lifeHabits.getHabitsData() != null) {
            habits = lifeHabits.getHabitsData();
        } else {
            // Initialize a new HabitsDto if no data exists
            habits = new HabitsDto();
            lifeHabits = lifeHabits != null ? lifeHabits : new LifeHabits();
            lifeHabits.setChildId(habitsDto.getChildId());
        }

        // Ensure non-null HygieneDto, MealDto, and SleepDto instances
        HygieneDto dto = habits.getHygiene() != null ? habits.getHygiene() : new HygieneDto();
        MealDto mealDto = habits.getMeal() != null ? habits.getMeal() : null;
        SleepDto sleepDto = habits.getSleep() != null ? habits.getSleep() : null;

        // Update HygieneDto fields
        dto.setEncopresis(habitsDto.getHygiene().getEncopresis());
        dto.setEnuresis(habitsDto.getHygiene().getEnuresis());
        dto.setBodyCare(habitsDto.getHygiene().getBodyCare());
        dto.setOther(habitsDto.getHygiene().getOther());
        dto.setLastEdit(habitsDto.getHygiene().getLastEdit());

        // Update the HabitsDto with new values
        habits.setHygiene(dto);
        habits.setMeal(mealDto);
        habits.setSleep(sleepDto);
        habits.setChildId(habitsDto.getChildId());

        // Serialize and save updated data
        lifeHabits.setHabitsData(habits);
        lifeHabitsRepository.save(lifeHabits);

        return habits;
    }

    public HabitsDto updateMealData(HabitsDto habitsDto) {
        log.info("Updating meal data for child with id: {}", habitsDto.getChildId());

        LifeHabits lifeHabits = lifeHabitsRepository.findByChildId(habitsDto.getChildId());
        HabitsDto habits;

        if (lifeHabits != null) {
            habits = lifeHabits.getHabitsData();
        } else {
            habits = new HabitsDto();
            lifeHabits = new LifeHabits();
            lifeHabits.setChildId(habitsDto.getChildId());
        }

        // Ensure non-null MealDto, SleepDto, and HygieneDto instances
        MealDto dto = habits.getMeal() != null ? habits.getMeal() : new MealDto();
        SleepDto sleepDto = habits.getSleep() != null ? habits.getSleep() : null;
        HygieneDto hygieneDto = habits.getHygiene() != null ? habits.getHygiene() : null;

        // Update MealDto fields
        dto.setBreakfast(habitsDto.getMeal().getBreakfast());
        dto.setLunch(habitsDto.getMeal().getLunch());
        dto.setDinner(habitsDto.getMeal().getDinner());
        dto.setSnack(habitsDto.getMeal().getSnack());
        dto.setDiet(habitsDto.getMeal().getDiet());
        dto.setLastEdit(habitsDto.getMeal().getLastEdit());

        // Update the HabitsDto with new values
        habits.setMeal(dto);
        habits.setHygiene(hygieneDto);
        habits.setSleep(sleepDto);

        // Serialize and save updated data
        lifeHabits.setHabitsData(habits);
        lifeHabitsRepository.save(lifeHabits);

        return habits;
    }

    public HabitsDto getHabitsData(Long childId, UserDto userDto) {
        LifeHabits lifeHabits = lifeHabitsRepository.findByChildId(childId);
        if (lifeHabits != null) {
            HabitsDto habitsData = SerializationUtils.clone(lifeHabits.getHabitsData());
            if (!PermissionUtils.hasPermission(userDto, EnumPermission.SLEEP_VIEW)) {
                habitsData.setSleep(null);
            }
            if (!PermissionUtils.hasPermission(userDto, EnumPermission.HYGIENE_VIEW)) {
                habitsData.setHygiene(null);
            }
            if (!PermissionUtils.hasPermission(userDto, EnumPermission.MEAL_VIEW)) {
                habitsData.setMeal(null);
            }
            return habitsData;
        }
        return null;
    }

}