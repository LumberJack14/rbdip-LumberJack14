UPDATE customers
SET first_name = CASE WHEN strpos(full_name, ' ') = length(full_name)
        THEN full_name ELSE split_part(full_name, ' ', 1) END,
    last_name = substr(full_name, length(split_part(full_name, ' ', 1)) + 2)
WHERE first_name IS NULL;
