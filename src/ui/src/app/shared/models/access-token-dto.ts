// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export interface AccessTokenDto {
  access_token: string;
  refresh_token: string;
  expires_in: number;
  user_id: string;
}
