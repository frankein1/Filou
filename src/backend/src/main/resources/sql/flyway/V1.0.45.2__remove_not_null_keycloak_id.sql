-- Remove the NOT NULL constraint on keycloak_id in the user table.
-- Users created via CSV import will no longer have a Keycloak account created immediately;
-- the Keycloak and Nextcloud accounts will be created by the NextcloudUpdateScheduler.
ALTER TABLE "user" ALTER COLUMN keycloak_id DROP NOT NULL;

