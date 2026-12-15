-- Instalasi profil saja pada proyek yang belum memiliki public.profiles.
-- Gunakan sebagai alternatif migrasi lengkap. Jalankan sekali, tanpa seed.
begin;
create schema if not exists private;
create table public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text not null,
  full_name text not null default '',
  phone text not null default '',
  avatar_url text not null default '',
  role text not null default 'user' check (role in ('user','admin','super_admin')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
alter table public.profiles enable row level security;
revoke all on public.profiles from public, anon, authenticated;
grant select, insert(id,email,full_name,phone,avatar_url),
  update(id,email,full_name,phone,avatar_url) on public.profiles to authenticated;
create policy profiles_select_own on public.profiles for select to authenticated
  using ((select auth.uid()) = id);
create policy profiles_insert_own on public.profiles for insert to authenticated
  with check ((select auth.uid()) = id and role = 'user');
create policy profiles_update_own on public.profiles for update to authenticated
  using ((select auth.uid()) = id) with check ((select auth.uid()) = id);
create function private.handle_new_user() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
  insert into public.profiles(id,email,full_name,phone,avatar_url,role)
  values (new.id,coalesce(new.email,''),
    coalesce(new.raw_user_meta_data->>'full_name',new.raw_user_meta_data->>'name',''),
    coalesce(new.raw_user_meta_data->>'phone',''),
    coalesce(new.raw_user_meta_data->>'avatar_url',new.raw_user_meta_data->>'picture',''),
    case when new.raw_app_meta_data->>'role' in ('admin','super_admin')
      then new.raw_app_meta_data->>'role' else 'user' end)
  on conflict(id) do nothing;
  return new;
end;
$$;
revoke execute on function private.handle_new_user() from public, anon, authenticated;
create trigger on_auth_user_created after insert on auth.users
  for each row execute function private.handle_new_user();
create temporary table profile_import on commit drop as
  select id,email,raw_user_meta_data,raw_app_meta_data from auth.users with no data;
create trigger import_profile after insert on profile_import
  for each row execute function private.handle_new_user();
insert into profile_import select id,email,raw_user_meta_data,raw_app_meta_data from auth.users;
commit;
