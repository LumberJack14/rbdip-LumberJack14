ALTER TABLE customers ADD COLUMN first_name varchar(255), ADD COLUMN last_name varchar(255);

CREATE FUNCTION sync_customer_names() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF (TG_OP = 'INSERT' AND NEW.full_name IS NOT NULL)
        OR (TG_OP = 'UPDATE' AND NEW.full_name IS DISTINCT FROM OLD.full_name) THEN
        NEW.first_name := CASE WHEN strpos(NEW.full_name, ' ') = length(NEW.full_name)
            THEN NEW.full_name ELSE split_part(NEW.full_name, ' ', 1) END;
        NEW.last_name := substr(NEW.full_name, length(NEW.first_name) + 2);
    ELSE
        NEW.full_name := concat_ws(' ', NEW.first_name, nullif(NEW.last_name, ''));
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER sync_customer_names BEFORE INSERT OR UPDATE OF full_name, first_name, last_name
ON customers FOR EACH ROW EXECUTE FUNCTION sync_customer_names();
