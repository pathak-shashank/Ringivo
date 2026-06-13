package com.ringivo.mapper;

import com.ringivo.dto.ConversationMessageResponse;
import com.ringivo.dto.ConversationResponse;
import com.ringivo.entity.Conversation;
import com.ringivo.entity.ConversationMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PatientMapper.class})
public interface ConversationMapper {

    @Mapping(target = "assignedUserId", source = "assignedUser.id")
    @Mapping(target = "assignedUserName", source = "assignedUser.name")
    ConversationResponse toResponse(Conversation conversation);

    @Mapping(target = "conversationId", source = "conversation.id")
    ConversationMessageResponse toMessageResponse(ConversationMessage message);
}
