-- Rolės, kurioms database.sql suteikia GRANT teises.
-- pg_dump jų nesukuria (rolės yra klasterio lygio objektai), todėl sukuriamos čia prieš dump'ą.
CREATE ROLE client_role NOLOGIN;
CREATE ROLE admin_role NOLOGIN;
CREATE ROLE support_role NOLOGIN;
