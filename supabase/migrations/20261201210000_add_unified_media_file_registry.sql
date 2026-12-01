create table if not exists public.media_files (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  bucket_id text not null check (bucket_id in ('bizfox-chat-files','customer-complaints','office-documents','task-expenses','task-reports')),
  object_path text not null,
  original_name text not null,
  mime_type text not null,
  size_bytes bigint not null check (size_bytes >= 0),
  entity_type text,
  entity_id uuid,
  uploaded_by uuid not null default auth.uid() references auth.users(id),
  created_at timestamptz not null default now(),
  unique(bucket_id, object_path)
);
create index if not exists media_files_org_created_idx on public.media_files(organization_id, created_at desc);
create index if not exists media_files_entity_idx on public.media_files(organization_id, entity_type, entity_id);
alter table public.media_files enable row level security;
grant select, insert, update, delete on public.media_files to authenticated;
drop policy if exists media_files_read_members on public.media_files;
create policy media_files_read_members on public.media_files for select to authenticated
using (private.is_org_member(organization_id));
drop policy if exists media_files_insert_members on public.media_files;
create policy media_files_insert_members on public.media_files for insert to authenticated
with check (private.is_org_member(organization_id) and uploaded_by = (select auth.uid()));
drop policy if exists media_files_update_managers on public.media_files;
create policy media_files_update_managers on public.media_files for update to authenticated
using (private.has_org_role(organization_id, array['owner','admin','manager']))
with check (private.has_org_role(organization_id, array['owner','admin','manager']));
drop policy if exists media_files_delete_authorized on public.media_files;
create policy media_files_delete_authorized on public.media_files for delete to authenticated
using (uploaded_by = (select auth.uid()) or private.has_org_role(organization_id, array['owner','admin','manager']));
