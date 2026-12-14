-- =============================================================================
-- Holiday.com — Seed 3 Akun Uji Coba Terdaftar & Terverifikasi (password123)
-- Jalankan setelah 20261214000001_holiday_auth_schema.sql di Supabase SQL Editor
--
-- Akun yang dibuat (semua password: password123):
--   1. Super Admin : admin@holiday.com    (role: super_admin)
--   2. Hakeem      : hakeem@holiday.com   (role: user)
--   3. Nisrinna    : nisrinna@holiday.com (role: user)
-- =============================================================================

create extension if not exists pgcrypto with schema extensions;

do $$
declare
    rec record;
    v_uid uuid;
    v_hash text;
begin
    for rec in
        select * from (
            values
                ('00000000-0000-4000-8000-000000000001'::uuid, 'admin@holiday.com',    'Super Admin', '+628110000001', 'super_admin'),
                ('00000000-0000-4000-8000-000000000002'::uuid, 'hakeem@holiday.com',   'Hakeem',      '+628120000002', 'user'),
                ('00000000-0000-4000-8000-000000000003'::uuid, 'nisrinna@holiday.com', 'Nisrinna',    '+628130000003', 'user')
        ) as t(seed_id, seed_email, seed_name, seed_phone, seed_role)
    loop
        v_hash := extensions.crypt('password123', extensions.gen_salt('bf'));

        select id into v_uid
        from auth.users
        where lower(email) = lower(rec.seed_email)
        limit 1;

        if v_uid is null then
            v_uid := rec.seed_id;

            insert into auth.users (
                instance_id,
                id,
                aud,
                role,
                email,
                encrypted_password,
                email_confirmed_at,
                raw_app_meta_data,
                raw_user_meta_data,
                created_at,
                updated_at,
                confirmation_token,
                recovery_token,
                email_change_token_new,
                email_change,
                is_sso_user
            ) values (
                '00000000-0000-0000-0000-000000000000'::uuid,
                v_uid,
                'authenticated',
                'authenticated',
                rec.seed_email,
                v_hash,
                now(),
                jsonb_build_object(
                    'provider', 'email',
                    'providers', jsonb_build_array('email'),
                    'role', rec.seed_role
                ),
                jsonb_build_object(
                    'full_name', rec.seed_name,
                    'phone', rec.seed_phone
                ),
                now(),
                now(),
                '',
                '',
                '',
                '',
                false
            );
        else
            update auth.users
            set encrypted_password = v_hash,
                email_confirmed_at = coalesce(email_confirmed_at, now()),
                raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || jsonb_build_object(
                    'provider', 'email',
                    'providers', jsonb_build_array('email'),
                    'role', rec.seed_role
                ),
                raw_user_meta_data = coalesce(raw_user_meta_data, '{}'::jsonb) || jsonb_build_object(
                    'full_name', rec.seed_name,
                    'phone', rec.seed_phone
                ),
                updated_at = now()
            where id = v_uid;
        end if;

        if not exists (
            select 1 from auth.identities
            where user_id = v_uid and provider = 'email'
        ) then
            insert into auth.identities (
                id,
                user_id,
                provider_id,
                identity_data,
                provider,
                last_sign_in_at,
                created_at,
                updated_at
            ) values (
                gen_random_uuid(),
                v_uid,
                v_uid::text,
                jsonb_build_object(
                    'sub', v_uid::text,
                    'email', rec.seed_email,
                    'email_verified', true,
                    'phone_verified', false
                ),
                'email',
                now(),
                now(),
                now()
            );
        end if;

        insert into public.profiles (id, email, full_name, phone, role)
        values (v_uid, rec.seed_email, rec.seed_name, rec.seed_phone, rec.seed_role)
        on conflict (id) do update
            set email = excluded.email,
                full_name = excluded.full_name,
                phone = excluded.phone,
                role = excluded.role,
                updated_at = now();
    end loop;
end $$;
