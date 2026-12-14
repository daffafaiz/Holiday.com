-- =============================================================================
-- Holiday.com — Supabase Auth, Profiles, Bookings, Travelers, Reviews & Storage
-- Jalankan 1x di Supabase Dashboard -> SQL Editor -> New query -> Run
-- Mengikuti Supabase Security Checklist & Postgres Best Practices:
--   • RLS aktif di semua tabel public
--   • Semua policy memakai TO authenticated + (select auth.uid()) untuk performa
--   • UPDATE policy selalu memiliki USING dan WITH CHECK + SELECT policy
--   • Trigger auto-profile berada di schema private (tidak terekspos Data API)
--   • Storage upsert policy mencakup SELECT, INSERT, UPDATE, dan DELETE
-- =============================================================================

-- 1. Schema internal untuk fungsi trigger (tidak terekspos ke Data API)
create schema if not exists private;

-- 2. Tabel profil pengguna (terhubung 1-ke-1 dengan auth.users)
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    email text not null,
    full_name text not null default '',
    phone text not null default '',
    avatar_url text not null default '',
    role text not null default 'user' check (role in ('user', 'admin', 'super_admin')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.profiles
    add column if not exists role text not null default 'user';

do $$
begin
    if not exists (
        select 1 from pg_constraint where conname = 'profiles_role_check'
    ) then
        alter table public.profiles
            add constraint profiles_role_check check (role in ('user', 'admin', 'super_admin'));
    end if;
end $$;

-- 3. Tabel pesanan cloud (sinkronisasi pesanan terkonfirmasi/riwayat)
create table if not exists public.orders (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    code text not null unique,
    title text not null,
    detail text not null,
    kind text not null,
    product_id text not null,
    start_date date not null,
    end_date date not null,
    quantity integer not null check (quantity > 0),
    unit_price bigint not null check (unit_price >= 0),
    subtotal bigint not null check (subtotal >= 0),
    discount bigint not null default 0 check (discount >= 0),
    promo text not null default '',
    total bigint not null check (total >= 0),
    method text not null,
    status text not null,
    created_at timestamptz not null default now()
);

create index if not exists orders_user_id_start_idx on public.orders (user_id, start_date desc);

-- 4. Tabel penumpang tersimpan (tanpa menyimpan nomor KTP mentah, hanya 4 digit terakhir)
create table if not exists public.saved_travelers (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    full_name text not null,
    birth_date date not null,
    id_type text not null,
    id_last4 text not null default '',
    created_at timestamptz not null default now()
);

create index if not exists saved_travelers_user_id_idx on public.saved_travelers (user_id);

-- 5. Tabel ulasan hotel
create table if not exists public.reviews (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    order_code text not null,
    product_id text not null,
    score integer not null check (score between 1 and 10),
    body text not null,
    created_at timestamptz not null default now(),
    unique (user_id, order_code)
);

create index if not exists reviews_user_id_idx on public.reviews (user_id);
create index if not exists reviews_product_id_idx on public.reviews (product_id);

-- 6. Ekspos akses tabel ke role Data API secara eksplisit (tetap dikunci RLS)
grant usage on schema public to anon, authenticated;
grant select, insert, update, delete on public.profiles to authenticated;
grant select, insert, update, delete on public.orders to authenticated;
grant select, insert, update, delete on public.saved_travelers to authenticated;
grant select on public.reviews to anon, authenticated;
grant insert, update, delete on public.reviews to authenticated;

-- 7. Aktifkan Row Level Security (RLS) di seluruh tabel public
alter table public.profiles enable row level security;
alter table public.orders enable row level security;
alter table public.saved_travelers enable row level security;
alter table public.reviews enable row level security;

-- 8. Policies: public.profiles (pemilik akun + akses baca untuk super_admin/admin via app_metadata JWT)
drop policy if exists "profiles_select_own" on public.profiles;
create policy "profiles_select_own" on public.profiles
    for select to authenticated
    using (
        (select auth.uid()) = id
        or coalesce((select auth.jwt() -> 'app_metadata' ->> 'role'), '') in ('admin', 'super_admin')
    );

drop policy if exists "profiles_insert_own" on public.profiles;
create policy "profiles_insert_own" on public.profiles
    for insert to authenticated
    with check ((select auth.uid()) = id and role = 'user');

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
    for update to authenticated
    using ((select auth.uid()) = id)
    with check (
        (select auth.uid()) = id
        and role = (select p.role from public.profiles p where p.id = (select auth.uid()))
    );

drop policy if exists "profiles_delete_own" on public.profiles;
create policy "profiles_delete_own" on public.profiles
    for delete to authenticated
    using ((select auth.uid()) = id);

-- 9. Policies: public.orders (pemilik akun + akses baca untuk super_admin/admin)
drop policy if exists "orders_select_own" on public.orders;
create policy "orders_select_own" on public.orders
    for select to authenticated
    using (
        (select auth.uid()) = user_id
        or coalesce((select auth.jwt() -> 'app_metadata' ->> 'role'), '') in ('admin', 'super_admin')
    );

drop policy if exists "orders_insert_own" on public.orders;
create policy "orders_insert_own" on public.orders
    for insert to authenticated
    with check ((select auth.uid()) = user_id);

drop policy if exists "orders_update_own" on public.orders;
create policy "orders_update_own" on public.orders
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

-- 10. Policies: public.saved_travelers (hanya pemilik akun)
drop policy if exists "travelers_select_own" on public.saved_travelers;
create policy "travelers_select_own" on public.saved_travelers
    for select to authenticated
    using ((select auth.uid()) = user_id);

drop policy if exists "travelers_insert_own" on public.saved_travelers;
create policy "travelers_insert_own" on public.saved_travelers
    for insert to authenticated
    with check ((select auth.uid()) = user_id);

drop policy if exists "travelers_update_own" on public.saved_travelers;
create policy "travelers_update_own" on public.saved_travelers
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

drop policy if exists "travelers_delete_own" on public.saved_travelers;
create policy "travelers_delete_own" on public.saved_travelers
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- 11. Policies: public.reviews (baca publik untuk halaman hotel, tulis hanya pemilik)
drop policy if exists "reviews_select_public" on public.reviews;
create policy "reviews_select_public" on public.reviews
    for select to anon, authenticated
    using (true);

drop policy if exists "reviews_insert_own" on public.reviews;
create policy "reviews_insert_own" on public.reviews
    for insert to authenticated
    with check ((select auth.uid()) = user_id);

drop policy if exists "reviews_update_own" on public.reviews;
create policy "reviews_update_own" on public.reviews
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

-- 12. Trigger otomatis membuat baris di public.profiles saat user baru mendaftar di auth.users
create or replace function private.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    assigned_role text;
begin
    -- PENTING: Role otorisasi HANYA diambil dari raw_app_meta_data (server-only), bukan raw_user_meta_data!
    assigned_role := coalesce(new.raw_app_meta_data ->> 'role', 'user');
    if assigned_role not in ('user', 'admin', 'super_admin') then
        assigned_role := 'user';
    end if;

    insert into public.profiles (id, email, full_name, phone, role)
    values (
        new.id,
        coalesce(new.email, ''),
        coalesce(new.raw_user_meta_data ->> 'full_name', ''),
        coalesce(new.raw_user_meta_data ->> 'phone', ''),
        assigned_role
    )
    on conflict (id) do update
        set email = excluded.email,
            role = excluded.role,
            updated_at = now();
    return new;
end;
$$;

revoke execute on function private.handle_new_user() from public, anon, authenticated;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute procedure private.handle_new_user();

-- 13. Storage bucket untuk foto profil (avatars) + policy upsert lengkap (SELECT + INSERT + UPDATE + DELETE)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('avatars', 'avatars', true, 2097152, array['image/jpeg', 'image/png', 'image/webp'])
on conflict (id) do nothing;

drop policy if exists "avatars_public_read" on storage.objects;
create policy "avatars_public_read" on storage.objects
    for select to anon, authenticated
    using (bucket_id = 'avatars');

drop policy if exists "avatars_insert_own" on storage.objects;
create policy "avatars_insert_own" on storage.objects
    for insert to authenticated
    with check (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = (select auth.uid())::text
    );

drop policy if exists "avatars_update_own" on storage.objects;
create policy "avatars_update_own" on storage.objects
    for update to authenticated
    using (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = (select auth.uid())::text
    )
    with check (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = (select auth.uid())::text
    );

drop policy if exists "avatars_delete_own" on storage.objects;
create policy "avatars_delete_own" on storage.objects
    for delete to authenticated
    using (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = (select auth.uid())::text
    );
