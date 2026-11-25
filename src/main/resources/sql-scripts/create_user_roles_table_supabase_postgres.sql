/*
 * This SQL script creates the "user_roles" table in the Supabase PostgreSQL database.
 * The table is used to store user roles for authentication and authorization purposes.
 * Each user can have a role of either 'USER' or 'ADMIN'.
 */
CREATE TABLE public.user_roles (
    user_id UUID PRIMARY KEY
        REFERENCES auth.users(id)
        ON DELETE CASCADE,

    role VARCHAR(20) NOT NULL DEFAULT 'USER'
        CHECK (role IN ('USER', 'ADMIN'))
);
