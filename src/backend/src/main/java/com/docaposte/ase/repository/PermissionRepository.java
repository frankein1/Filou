// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;


import java.util.List;
import java.util.Set;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docaposte.ase.dto.ProfilePermissionLevelDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.entity.PermissionGroup;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    @Cacheable("allPermissionGroup")
    @Query(value = "from PermissionGroup order by sortOrder")
    List<PermissionGroup> getAllPermissionGroups();


    @Cacheable("profilesMaxPermissionLevel")
    @Query(value = """
            SELECT profile.id_profile as profileId,
                   pg.group_code as permissionGroupCode,
                   max(p.level_permission) as permissionMaxLevel  from permission p
                join profile_permission pp on pp.id_permission = p.id_permission and pp.id_department=:departmentId
                join profile profile on profile.id_profile = pp.id_profile
                join permission_group pg on  pg.id_permission_group = p.id_permission_group
            group by profile.id_profile, pg.group_code
            """, nativeQuery = true)
    List<ProfilePermissionLevelDto> getAllProfilesMaxPermissionLevel(@Param("departmentId") Long departmentId);

    @Query(value = """
            SELECT p.* from permission p
                join profile_permission pp on pp.id_permission = p.id_permission and pp.id_department=:departmentId
                join profile profile on profile.id_profile = pp.id_profile
            WHERE profile.profile_code = :profileCode
            """, nativeQuery = true)
    List<Permission> getPermissionsByProfile(@Param("profileCode") String profileCode, @Param("departmentId") Long departmentId);

    /**
     * 1) Common permissions for profil
     * 2) Add allow permissions
     * 3) Remove denied permissions
     * @param idUser
     * @return
     */
    @Query(value = """
            SELECT distinct * FROM (
                SELECT p.*  FROM permission AS p
                JOIN profile_permission AS pp ON p.id_permission = pp.id_permission
                JOIN profile  ON profile.id_profile = pp.id_profile
                JOIN "user" u  ON profile.id_profile = u.id_profile
                JOIN person person  ON person.id_person = u.id_person
                JOIN department dep  ON person.id_department = dep.id_department
                WHERE u.id_user=:idUser
                      and pp.id_department=dep.permission_departement_id

                UNION

                SELECT p2.*  FROM permission AS p2
                JOIN permission_user_override AS upo1 ON p2.id_permission = upo1.id_permission
                WHERE upo1.id_user = :idUser
                      AND upo1.override_type = 'ALLOW'
                      AND (upo1.id_child is null OR upo1.id_child=:idChild)
            ) AS sub_perm
                where type_permission in (:permissionTypes)

            EXCEPT SELECT p3.*
                FROM permission AS p3 JOIN permission_user_override AS upo2
                ON p3.id_permission = upo2.id_permission
                WHERE upo2.id_user = :idUser
                    AND upo2.override_type = 'DENY'
                    AND (upo2.id_child is null OR upo2.id_child=:idChild)
                    AND p3.type_permission in (:permissionTypes)
            """, nativeQuery = true)
    List<Permission> getPermissionsByUser(
            @Param("idUser") Long idUser,
            @Param("idChild") Long idChild,
            @Param("permissionTypes") List<String> permissionTypes);

    @Modifying
    @Query(value = """
            delete from permission_user_override where
                id_child=:idChild and
                id_user=:idUser and
                id_permission in (select id_permission from permission where id_permission_group=:permissionGroupId)
            """, nativeQuery = true)
    void deletePermissionOverride(@Param("idUser") Long idUser, @Param("idChild") Long idChild, @Param("permissionGroupId") Long permissionGroupId);


    List<Permission> getByGroupId(Long groupId);


    @Query(value = """
            select distinct pg.* from permission_group as pg
                JOIN permission as p ON p.id_permission_group = pg.id_permission_group
                where p.code_permission in (:permissionsCode)
            """, nativeQuery = true)
    List<PermissionGroup> getPermissionGroupsFromPermissionsCode(@Param("permissionsCode") Set<String> permissionsCode);

    @Query(value = """
            select distinct dep.* from profile_permission as pp
                JOIN department dep on pp.id_department = dep.id_department
            """, nativeQuery = true)
    List<Department> getDepartmentsWithPermission();

    Permission findByCodePermission(String permission);

    List<Permission> findByDisplayTrueOrderBySortOrderAsc();

}
