// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

interface Manager {
    name: string;
    phone: string;
    email: string;
  }
  
  export interface Hobbies {
    hobby: string;
    frequency: string;
    manager: Manager;  // Object for manager details
  }