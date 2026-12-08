
package com.studybud.service;

import com.studybud.dto.request.CreateAdminRoomRequest;
import com.studybud.dto.response.AdminRoomListResponse;
import com.studybud.dto.response.AdminRoomResponse;
import com.studybud.entity.Message;
import com.studybud.entity.Room;
import com.studybud.entity.User;
import com.studybud.entity.Topic;
import com.studybud.repository.MessageRepository;
import com.studybud.repository.RoomRepository;
import com.studybud.repository.TopicRepository;
import com.studybud.repository.UserRepository;
import com.studybud.util.AdminRoomCursor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminRoomService {

    private final RoomRepository roomRepository;
    private final MessageRepository messageRepository;
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;

    public AdminRoomService(
            RoomRepository roomRepository,
            MessageRepository messageRepository,
            TopicRepository topicRepository, UserRepository userRepository
    ) {
        this.roomRepository = roomRepository;
        this.messageRepository = messageRepository;
        this.topicRepository = topicRepository;
        this.userRepository = userRepository;
    }

    // Get a single room with complete details
    @Transactional(readOnly = true)
    public AdminRoomResponse getRoomResponse(Long roomId) {

        Room room = roomRepository.findAdminRoomById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Room not found.")
                );

        List<Message> messages =
                messageRepository.findByRoomIdOrderByCreatedDesc(roomId);

        User host = room.getHost();

        List<Long> topicIds = room.getTopics()
                .stream()
                .map(topic -> topic.getId())
                .toList();

        List<String> topicNames = room.getTopics()
                .stream()
                .map(topic -> topic.getName())
                .toList();

        List<AdminRoomResponse.ParticipantDetail> participantDetails =
                room.getParticipants()
                        .stream()
                        .map(participant ->
                                new AdminRoomResponse.ParticipantDetail(
                                        participant.getId(),
                                        participant.getName() != null
                                                ? participant.getName()
                                                : participant.getUsername(),
                                        participant.getUsername(),
                                        participant.getAvatar()
                                )
                        )
                        .toList();

        List<AdminRoomResponse.AdminMessage> messageResponses =
                messages.stream()
                        .map(message -> {
                            User messageUser = message.getUser();

                            return new AdminRoomResponse.AdminMessage(
                                    message.getId(),
                                    messageUser.getId(),
                                    messageUser.getName() != null
                                            ? messageUser.getName()
                                            : messageUser.getUsername(),
                                    message.getBody(),
                                    message.getCreated()
                            );
                        })
                        .toList();

        return new AdminRoomResponse(
                room.getId(),
                room.getName(),
                room.getDescription(),
                host != null ? host.getId() : null,
                host != null
                        ? (host.getName() != null
                        ? host.getName()
                        : host.getUsername())
                        : null,
                topicIds,
                topicNames,
                room.getParticipants()
                        .stream()
                        .map(User::getId)
                        .toList(),
                participantDetails.size(),
                participantDetails,
                messageResponses.size(),
                messageResponses,
                room.getCreated(),
                room.getUpdated()
        );
    }

    // Get all filtered rooms (existing method)
    @Transactional(readOnly = true)
    public List<AdminRoomResponse> getAdminRooms(
            String roomFilter,
            String topicFilter,
            String hostFilter
    ) {

        RoomFilters filters = parseFilters(
                roomFilter,
                topicFilter,
                hostFilter
        );

        List<Room> rooms = roomRepository.findAdminRooms(
                filters.roomId(),
                filters.roomName(),
                filters.topicId(),
                filters.topicName(),
                filters.hostId(),
                filters.hostUsername()
        );

        return rooms.stream()
                .map(room -> getRoomResponse(room.getId()))
                .toList();
    }

    // Paginated admin room listing
    @Transactional(readOnly = true)
    public AdminRoomListResponse getPaginatedAdminRooms(
            String roomFilter,
            String topicFilter,
            String hostFilter,
            String cursorValue,
            Integer requestedLimit
    ) {

        int limit = requestedLimit == null
                ? 25
                : Math.min(Math.max(requestedLimit, 1), 100);

        RoomFilters filters = parseFilters(
                roomFilter,
                topicFilter,
                hostFilter
        );

        // Count matching rooms
        long totalCount = roomRepository.findAdminRooms(
                filters.roomId(),
                filters.roomName(),
                filters.topicId(),
                filters.topicName(),
                filters.hostId(),
                filters.hostUsername()
        ).size();

        // Decode cursor
        AdminRoomCursor.Cursor cursor = null;

        if (cursorValue != null && !cursorValue.isBlank()) {
            cursor = AdminRoomCursor.decode(cursorValue);

            if (!"next".equals(cursor.direction())) {
                throw new IllegalArgumentException(
                        "Previous cursor navigation is not implemented yet."
                );
            }
        }

        // Cursor position
        var cursorCreated = cursor == null
                ? null
                : cursor.created();

        Long cursorId = cursor == null
                ? null
                : cursor.id();

        // Fetch one extra record to determine whether another page exists
        List<Room> rooms = roomRepository.findAdminRoomsAfterCursor(
                filters.roomId(),
                filters.roomName(),
                filters.topicId(),
                filters.topicName(),
                filters.hostId(),
                filters.hostUsername(),
                cursorCreated,
                cursorId,
                PageRequest.of(0, limit + 1)
        );

        boolean hasMore = rooms.size() > limit;

        if (hasMore) {
            rooms = rooms.subList(0, limit);
        }

        // Map rooms to response DTOs
        List<AdminRoomResponse> data = rooms.stream()
                .map(room -> getRoomResponse(room.getId()))
                .toList();

        // Generate next cursor
        String nextCursor = null;

        if (hasMore && !rooms.isEmpty()) {
            Room lastRoom = rooms.get(rooms.size() - 1);

            nextCursor = AdminRoomCursor.encode(
                    "next",
                    lastRoom.getCreated(),
                    lastRoom.getId()
            );
        }

        AdminRoomListResponse.Pagination pagination =
                new AdminRoomListResponse.Pagination(
                        limit,
                        totalCount,
                        nextCursor,
                        null,
                        hasMore,
                        cursor != null,
                        null,
                        null
                );

        return new AdminRoomListResponse(data, pagination);
    }

    // Parse room, topic and host filters
    private RoomFilters parseFilters(
            String roomFilter,
            String topicFilter,
            String hostFilter
    ) {

        Long roomId = null;
        String roomName = null;

        Long topicId = null;
        String topicName = null;

        Long hostId = null;
        String hostUsername = null;

        if (roomFilter != null && !roomFilter.isBlank()) {
            String value = roomFilter.trim();

            if (value.matches("\\d+")) {
                roomId = Long.parseLong(value);
            } else {
                roomName = value;
            }
        }

        if (topicFilter != null && !topicFilter.isBlank()) {
            String value = topicFilter.trim();

            if (value.matches("\\d+")) {
                topicId = Long.parseLong(value);
            } else {
                topicName = value;
            }
        }

        if (hostFilter != null && !hostFilter.isBlank()) {
            String value = hostFilter.trim();

            if (value.matches("\\d+")) {
                hostId = Long.parseLong(value);
            } else {
                hostUsername = value;
            }
        }

        return new RoomFilters(
                roomId,
                roomName,
                topicId,
                topicName,
                hostId,
                hostUsername
        );
    }

    public TopicRepository getTopicRepository() {
        return topicRepository;
    }

    private record RoomFilters(
            Long roomId,
            String roomName,
            Long topicId,
            String topicName,
            Long hostId,
            String hostUsername
    ) {}



    @Transactional
    public AdminRoomResponse createRoom(CreateAdminRoomRequest request) {

        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Room name is required.");
        }

        Room room = new Room();
        room.setName(request.name());
        room.setDescription(request.description());

        if (request.host() != null) {
            User host = userRepository.findById(request.host())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Host not found.")
                    );

            room.setHost(host);
        }

        List<Topic> topics = request.topics() == null
                ? List.of()
                : topicRepository.findAllById(request.topics());

        if (request.topics() != null
                && topics.size() != request.topics().stream().distinct().count()) {
            throw new IllegalArgumentException("One or more topics do not exist.");
        }

        room.setTopics(new java.util.HashSet<>(topics));

        Room savedRoom = roomRepository.save(room);

        return getRoomResponse(savedRoom.getId());
    }
}
