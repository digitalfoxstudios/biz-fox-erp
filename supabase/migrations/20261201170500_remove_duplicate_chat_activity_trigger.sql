drop trigger if exists chat_messages_bump_conversation_activity on public.chat_messages;
drop function if exists private.bump_chat_conversation_activity();
