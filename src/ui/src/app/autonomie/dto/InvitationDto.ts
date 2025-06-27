// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Child, thematicList } from "./AutonomyDto";

export interface InvitationDto{

    children: Child[];
    thematicList: thematicList[];
    purpose: string;
    sentDate: Date;    
    proID: number;
    formId?: number;
}