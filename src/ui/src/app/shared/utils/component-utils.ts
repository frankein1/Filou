// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export abstract class ComponentUtils {
  public static preventNonDigits(event: KeyboardEvent, value: any, length: number) {
    const char = event.key;
    if (char !== 'Enter' && (!(/[0-9]/.test(char)) || (value && value.length >= length))) {
      event.preventDefault();
    }
  }
}
