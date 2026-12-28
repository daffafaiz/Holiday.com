-- Pelengkap oauth_profiles.sql: log pemesanan per akun. Jalankan sekali.
-- Pengguna hanya bisa menambah dan membaca log miliknya. Log ikut terhapus saat akun dihapus.
begin;
create table public.booking_logs (
  order_id uuid not null,
  seq bigint not null,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  code text not null check (char_length(code) <= 40),
  title text not null check (char_length(title) <= 300),
  message text not null check (char_length(message) <= 300),
  total bigint not null check (total >= 0),
  zone text not null check (char_length(zone) <= 60),
  logged_at timestamptz not null,
  primary key (order_id, seq)
);
create index booking_logs_user_time on public.booking_logs(user_id, logged_at desc);
alter table public.booking_logs enable row level security;
revoke all on public.booking_logs from public, anon, authenticated;
grant select, insert(order_id,seq,code,title,message,total,zone,logged_at) on public.booking_logs to authenticated;
create policy booking_logs_select_own on public.booking_logs for select to authenticated
  using ((select auth.uid()) = user_id);
create policy booking_logs_insert_own on public.booking_logs for insert to authenticated
  with check ((select auth.uid()) = user_id);
commit;
