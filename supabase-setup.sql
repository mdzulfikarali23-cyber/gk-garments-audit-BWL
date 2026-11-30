-- BWL-02 Audit Report: Supabase database setup
-- Run this entire file once in Supabase SQL Editor.

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default '',
  role text not null default 'auditor' check (role in ('admin','auditor')),
  created_at timestamptz not null default now()
);

create table if not exists public.audit_reports (
  id uuid primary key default gen_random_uuid(),
  created_by uuid not null references auth.users(id),
  audit_date date not null,
  shift text not null default 'Day Shift',
  line_no integer not null check (line_no between 1 and 3),
  machine_no integer not null check (machine_no between 1 and 54),
  machine_brand text not null default '',
  batch_no text not null default '',
  auditor_name text not null default '',
  finding text not null,
  responsible_person text not null default '',
  status text not null default 'Open' check (status in ('Open','Pending','Closed')),
  batch_photos jsonb not null default '[]'::jsonb,
  finding_photos jsonb not null default '[]'::jsonb,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- Enforce the agreed machine ranges for each audit line (safe to re-run).
do $
begin
  if not exists (
    select 1 from pg_constraint
    where conname = 'audit_reports_line_machine_check'
      and conrelid = 'public.audit_reports'::regclass
  ) then
    alter table public.audit_reports
      add constraint audit_reports_line_machine_check check (
        (line_no = 1 and machine_no between 1 and 18) or
        (line_no = 2 and machine_no between 19 and 36) or
        (line_no = 3 and machine_no between 37 and 54)
      );
  end if;
end $;

create index if not exists audit_reports_created_at_idx on public.audit_reports(created_at desc);
create index if not exists audit_reports_line_machine_idx on public.audit_reports(line_no,machine_no);
create index if not exists audit_reports_status_idx on public.audit_reports(status);

create or replace function public.handle_new_user()
returns trigger language plpgsql security definer set search_path = public
as $$
begin
  insert into public.profiles(id, full_name, role)
  values (new.id, coalesce(new.raw_user_meta_data->>'full_name',''), 'auditor')
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute procedure public.handle_new_user();

create or replace function public.is_admin()
returns boolean language sql stable security definer set search_path = public
as $$
  select exists (select 1 from public.profiles where id = auth.uid() and role = 'admin');
$$;

alter table public.profiles enable row level security;
alter table public.audit_reports enable row level security;

drop policy if exists "Authenticated users can view profiles" on public.profiles;
create policy "Authenticated users can view profiles"
on public.profiles for select to authenticated using (true);

drop policy if exists "Users can update own profile name" on public.profiles;
drop policy if exists "Admins can update profiles" on public.profiles;
create policy "Admins can update profiles"
on public.profiles for update to authenticated
using (public.is_admin())
with check (public.is_admin());

drop policy if exists "Authenticated users can view all audit reports" on public.audit_reports;
create policy "Authenticated users can view all audit reports"
on public.audit_reports for select to authenticated using (true);

drop policy if exists "Auditors can create reports" on public.audit_reports;
create policy "Auditors can create reports"
on public.audit_reports for insert to authenticated
with check (created_by = auth.uid());

drop policy if exists "Admins can update any report; authors can update own" on public.audit_reports;
create policy "Admins can update any report; authors can update own"
on public.audit_reports for update to authenticated
using (created_by = auth.uid() or public.is_admin())
with check (created_by = auth.uid() or public.is_admin());

drop policy if exists "Admins can delete reports" on public.audit_reports;
create policy "Admins can delete reports"
on public.audit_reports for delete to authenticated
using (public.is_admin());

-- Private image storage. Files are visible only to signed-in users.
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('audit-photos','audit-photos',false,10485760,array['image/jpeg','image/png','image/webp'])
on conflict (id) do update set public = false, file_size_limit = 10485760;

drop policy if exists "Authenticated users can view audit photos" on storage.objects;
create policy "Authenticated users can view audit photos"
on storage.objects for select to authenticated
using (bucket_id = 'audit-photos');

drop policy if exists "Authenticated users can upload audit photos" on storage.objects;
create policy "Authenticated users can upload audit photos"
on storage.objects for insert to authenticated
with check (bucket_id = 'audit-photos' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "Owners or admins can delete audit photos" on storage.objects;
create policy "Owners or admins can delete audit photos"
on storage.objects for delete to authenticated
using (bucket_id = 'audit-photos' and ((storage.foldername(name))[1] = auth.uid()::text or public.is_admin()));

-- Realtime updates for reports.
do $$
begin
  alter publication supabase_realtime add table public.audit_reports;
exception when duplicate_object then null;
when others then null;
end $$;

-- IMPORTANT: after the first user signs up, promote that account to admin:
-- update public.profiles set role = 'admin' where id = (select id from auth.users where email = 'YOUR_ADMIN_EMAIL');
