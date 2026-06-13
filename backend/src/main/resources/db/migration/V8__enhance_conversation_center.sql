alter table conversations add column conversation_type varchar(30) not null default 'WHATSAPP';
alter table conversations add column source varchar(80);
alter table conversations add column last_message_time timestamptz;

update conversations
set last_message_time = last_message_at
where last_message_time is null;

alter table conversations add constraint chk_conversations_type
    check (conversation_type in ('WHATSAPP', 'MISSED_CALL', 'BOOKING_SIMULATOR', 'WEB_CHAT', 'MOBILE_APP', 'SYSTEM'));

create index idx_conversations_clinic_type on conversations(clinic_id, conversation_type);
create index idx_conversations_last_message_time on conversations(clinic_id, last_message_time desc);

do $$
declare
    constraint_name text;
begin
    select con.conname into constraint_name
    from pg_constraint con
    join pg_class rel on rel.oid = con.conrelid
    where rel.relname = 'conversation_messages'
      and con.contype = 'c'
      and pg_get_constraintdef(con.oid) like '%sender_type%';

    if constraint_name is not null then
        execute format('alter table conversation_messages drop constraint %I', constraint_name);
    end if;
end $$;

alter table conversation_messages add constraint chk_conversation_messages_sender_type
    check (sender_type in ('PATIENT', 'USER', 'BOT', 'SYSTEM'));
