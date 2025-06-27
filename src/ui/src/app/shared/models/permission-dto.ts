// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Identity } from "src/app/profile/dto/identity.interface";
import { Child, Profile, User } from "src/app/shared/models/user";

export interface Permission {
    code : string;
}

export interface PermissionGroup {
    id : number;
    label : string;
    groupCode : string;
    navigationCode : string;
    maxUserLevel : number;
    maxProfileLevel : number;
    permissionOptions : PermissionOption[];
    icon : string;
}

export interface PermissionOption {
    level : number;
    icon : string;
    title : string;
    text : string;
}

export interface ChildUserPermission {
    child : Child;
    userPermissions : UserPermission[];
    userPermissionsOriginal : string;
    visible : boolean;
    profile: Profile;
    isModificationMode : boolean;
    isDirty : boolean;
}
  
export interface UserPermission {
    idUser: number;
    firstName: string;
    lastName: string;
    profile: Profile;
    permissionGroups : PermissionGroup[];
    editable : boolean;
}

export interface ChildUserPermissionResponse {
    childUserPermissions : ChildUserPermission[];
    permissionGroups : PermissionGroup[];
}
  

export interface PermissionSummary {
    profiles : Profile[];
    permissionProfileSummaryList : PermissionProfileSummary[];
}

export interface PermissionProfileSummary {
    permissions : Permission[];
    mapRightLevels : {key : string, level : PermissionLevelSummary}
}

export interface PermissionLevelSummary {
    view : boolean;
    edit : boolean;
    delete : boolean;
}