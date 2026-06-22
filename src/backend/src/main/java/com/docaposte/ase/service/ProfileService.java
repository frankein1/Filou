// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.repository.ProfileRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ProfileService {

    private ProfileRepository profileRepository;

    public void createProfile(Profile profile){
        profileRepository.save(profile);
    }

    public Profile findByProfileCode(String profileCode){
        return profileRepository.findByProfileCode(profileCode);
    }

    public Profile findByProfileCode(EnumProfile profileCode){
        return profileRepository.findByProfileCode(profileCode.name());
    }

    public Profile findByProfileIdExt(long id){
        return profileRepository.findByProfileIdExt(id);
    }

    public List<Profile> findAll() {
        return profileRepository.findAll();
    }
}
