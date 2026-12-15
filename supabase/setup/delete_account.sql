-- Pelengkap oauth_profiles.sql: pengguna menghapus akunnya sendiri dari aplikasi.
-- Baris auth.identities, auth.sessions, dan public.profiles ikut terhapus lewat foreign key.
begin;
create or replace function public.delete_own_account() returns void
language plpgsql security definer set search_path = '' as $$
begin
  if auth.uid() is null then
    raise exception 'not authenticated' using errcode = '42501';
  end if;
  delete from auth.users where id = auth.uid();
end;
$$;
revoke execute on function public.delete_own_account() from public, anon;
grant execute on function public.delete_own_account() to authenticated;
commit;
