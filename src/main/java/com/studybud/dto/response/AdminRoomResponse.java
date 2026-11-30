package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record AdminRoomResponse(
        Long id,
        String name,
        String description,
        Long host,

        @JsonProperty("host_name")
        String hostName,

        List<Long> topics,

        @JsonProperty("topic_names")
        List<String> topicNames,

        List<Long> participants,

        @JsonProperty("participants_count")
        long participantsCount,

        @JsonProperty("participant_details")
        List<ParticipantDetail> participantDetails,

        @JsonProperty("messages_count")
        long messagesCount,

        List<AdminMessage> messages,

        LocalDateTime created,
        LocalDateTime updated
) {
    public record ParticipantDetail(
            Long id,
            String name,
            String username,
            String avatar
    ) {}

    public record AdminMessage(
            Long id,
            Long user,

            @JsonProperty("user_name")
            String userName,

            String body,
            LocalDateTime created
    ) {}
}