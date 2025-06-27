-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table tracking_change rename to tracking_event;
alter sequence tracking_change_id_seq rename to tracking_event_id_seq;