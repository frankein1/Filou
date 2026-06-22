-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

UPDATE notification_model
SET message = '%NAME_PRO% t’a envoyé un nouveau questionnaire. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.'
WHERE sub_type = 'AUTONOMY_INVITATION' and channel = 'PUSH';

UPDATE notification_model
SET message = 'Bonjour, %NAME_PRO% t’a envoyé un questionnaire sur ton Fil. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.'
WHERE sub_type = 'AUTONOMY_INVITATION' and channel = 'SMS';

UPDATE notification_model
SET message = 'Rappel : %NAME_PRO% t''a envoyé un nouveau questionnaire. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.'
WHERE sub_type = 'AUTONOMY_REMINDER_TO_START' and channel = 'PUSH';

UPDATE notification_model
SET message = 'Bonjour, %NAME_PRO% t''a envoyé un questionnaire sur ton Fil. Il est accessible dans le menu autonomie, nous te rappelons que tu es invité(e) à y répondre.'
WHERE sub_type = 'AUTONOMY_REMINDER_TO_START' and channel = 'SMS';