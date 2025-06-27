// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.nextcloud;

import com.docaposte.ase.dto.UserDto;
import lombok.*;

@Data
@AllArgsConstructor
public class NextcloudGeneralContext {
    @NonNull
    UserDto user;
}
