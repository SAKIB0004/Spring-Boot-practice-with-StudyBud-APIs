package com.studybud.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AdminRoomListResponse(
        List<AdminRoomResponse> data,
        Pagination pagination
) {
    public record Pagination(
            Integer limit,
            long count,

            @JsonProperty("next_cursor")
            String nextCursor,

            @JsonProperty("prev_cursor")
            String prevCursor,

            @JsonProperty("has_more")
            boolean hasMore,

            @JsonProperty("has_prev")
            boolean hasPrev,

            @JsonProperty("next_url")
            String nextUrl,

            @JsonProperty("prev_url")
            String prevUrl
    ) {}
}