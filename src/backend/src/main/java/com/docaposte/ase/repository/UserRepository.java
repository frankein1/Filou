// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Set;

import com.docaposte.ase.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.dto.ChildUserProjection;
import com.docaposte.ase.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

    User findByPersonEmail(String mail);

    User findByKeycloakId(String keycloakId);
    User findByIdUser(Long userId);

    User findByNextcloudId(String nextcloudId);

    List<User> findByKeycloakIdIn(List<String> userIds);

    @Query(value = """
            select child.id_child as childId, u.id_user as userId,
                   person.first_name as userFirstName , person.last_name as userFamilyName,
                   profile.profile_label as userProfileLabel, profile.id_profile as userProfileId,
                   u.nextcloud_id as nextcloudId, profile.profile_code as userProfileCode,
                    profile.profile_type as userProfileType
            from child, "user" u
            join person person on person.id_person=u.id_person
            join profile on profile.id_profile = u.id_profile
            left join professional prof on u.id_user = prof.id_user
            left join child_professional cp on cp.id_professional=prof.id_professional
            left join family on u.id_user = family.id_user
            left join child_family cf on cf.id_family= family.id_family
            where
                 child.id_child in (:childrenIds)
                 and (child.id_child = cp.id_child or child.id_child = cf.id_child or child.id_user = u.id_user)
             """, nativeQuery = true)
    List<ChildUserProjection> getUsersRelatedToChildrenList(@Param("childrenIds") Set<Long> childrenIds);

    User findByPerson(Person person);

    void deleteByPersonId(Long id);

    User getByPersonId(Long id);
}
