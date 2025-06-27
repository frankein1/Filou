// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity.contacts;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "contacts_contact_needtypes")
@IdClass(ContactsNeedType.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactsNeedType {

    @Id
    @ManyToOne
    @JoinColumn(name = "contact_id", referencedColumnName = "id", nullable = false,
            foreignKey = @ForeignKey(name = "contacts_contact_needtypes_contacts_id_fk"))
    private Contact contact;

    @Id
    @ManyToOne
    @JoinColumn(name = "need_code", referencedColumnName = "need_code", nullable = false,
            foreignKey = @ForeignKey(name = "contacts_contact_needtypes_needtype_code_fk"))
    private NeedType needType;

}