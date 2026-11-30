package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record AdminDashboardResponse(

        @JsonProperty("total_users")
        long totalUsers,

        @JsonProperty("active_users")
        long activeUsers,

        @JsonProperty("inactive_users")
        long inactiveUsers,

        @JsonProperty("total_rooms")
        long totalRooms,

        @JsonProperty("total_topics")
        long totalTopics,

        @JsonProperty("recent_users")
        List<RecentUser> recentUsers,

        @JsonProperty("recent_rooms")
        List<RecentRoom> recentRooms

) {

    public record RecentUser(
            Long id,
            String name,
            String email,

            @JsonProperty("date_joined")
            LocalDateTime dateJoined
    ) {}

    public record RecentRoom(
            Long id,
            String name,
            LocalDateTime created
    ) {}
}