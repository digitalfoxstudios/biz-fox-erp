create or replace function private.bump_chat_conversation_activity()
returns trigger
language plpgsql
security definer
set search_path = pg_catalog, public
as $$
begin
  update public.chat_conversations
     set last_message_at = new.created_at
   where id = new.conversation_id
     and organization_id = new.organization_id;
  return new;
end;
$$;

revoke all on function private.bump_chat_conversation_activity() from public, anon, authenticated;

drop trigger if exists chat_messages_bump_conversation_activity on public.chat_messages;
create trigger chat_messages_bump_conversation_activity
after insert on public.chat_messages
for each row execute function private.bump_chat_conversation_activity();

do $$
begin
  if not exists (
    select 1 from pg_publication_tables
     where pubname = 'supabase_realtime'
       and schemaname = 'public'
       and tablename = 'chat_conversations'
  ) then
    alter publication supabase_realtime add table public.chat_conversations;
  end if;
end
$$;
