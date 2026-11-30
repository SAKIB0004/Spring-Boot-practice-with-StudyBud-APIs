package com.studybud.dto.response;

import java.util.List;

public record TopicResponse(
        Long id,
        String name,
        List<HostResponse> hosts,
        long roomCount
) {

    public record HostResponse(
            Long id,
            String name
    ) {
    }
}