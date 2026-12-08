package com.studybud.dto.request;

import java.util.List;

public record CreateAdminRoomRequest(
        String name,
        String description,
        Long host,
        List<Long> topics
) {}