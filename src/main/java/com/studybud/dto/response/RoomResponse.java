
package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record RoomResponse(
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
        List<ParticipantResponse> participantDetails,

        @JsonProperty("messages_count")
        long messagesCount,

        LocalDateTime updated,
        LocalDateTime created
) {

    public record ParticipantResponse(
            Long id,
            String name,
            String username,
            String avatar
    ) {
    }
}
