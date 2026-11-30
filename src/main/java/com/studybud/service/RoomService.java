package com.studybud.service;

import com.studybud.dto.response.RoomResponse;
import com.studybud.dto.response.ParticipantResponse;
import com.studybud.dto.request.CreateRoomRequest;
import com.studybud.dto.request.UpdateRoomRequest;
import com.studybud.entity.Room;
import com.studybud.entity.User;
import com.studybud.entity.Topic;
import com.studybud.entity.Role;
import com.studybud.repository.MessageRepository;
import com.studybud.repository.RoomRepository;
import com.studybud.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;

@Service
public class RoomService {

    private static final String MEDIA_URL = "/images/";

    private final RoomRepository roomRepository;
    private final MessageRepository messageRepository;
    private final TopicRepository topicRepository;

    public RoomService(
            RoomRepository roomRepository,
            MessageRepository messageRepository,
            TopicRepository topicRepository
    ) {
        this.roomRepository = roomRepository;
        this.messageRepository = messageRepository;
        this.topicRepository = topicRepository;
    }

    // Get all rooms
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // Get room by ID (existing method)
    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    // Get room details using Django-compatible response
    @Transactional(Transactional.TxType.SUPPORTS)
    public RoomResponse getRoomDetailsById(Long roomId) {

        Room room = roomRepository.findWithDetailsById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found."
                ));

        User host = room.getHost();

        Long hostId = host != null ? host.getId() : null;

        String hostName = host != null ? getDisplayName(host) : null;

        List<Long> topicIds = room.getTopics().stream().map(topic -> topic.getId()).toList();

        List<String> topicNames = room.getTopics().stream().map(topic -> topic.getName()).toList();

        List<Long> participantIds = room.getParticipants().stream().map(User::getId).toList();

        List<RoomResponse.ParticipantResponse> participantDetails =
                room.getParticipants().stream().map(participant ->
                                new RoomResponse.ParticipantResponse(
                                        participant.getId(),
                                        getDisplayName(participant),
                                        participant.getUsername(),
                                        getAvatarUrl(participant.getAvatar())
                                )
                        )
                        .toList();

        long messagesCount = messageRepository.countByRoomId(roomId);

        return new RoomResponse(
                room.getId(),
                room.getName(),
                room.getDescription(),
                hostId,
                hostName,
                topicIds,
                topicNames,
                participantIds,
                participantIds.size(),
                participantDetails,
                messagesCount,
                room.getUpdated(),
                room.getCreated()
        );
    }

    private String getDisplayName(User user) {
        if (user.getName() != null && !user.getName().isBlank()) {
            return user.getName();
        }

        return user.getUsername();
    }

    private String getAvatarUrl(String avatar) {
        if (avatar == null || avatar.isBlank()) {
            return null;
        }

        if (avatar.startsWith("http://")
                || avatar.startsWith("https://")
                || avatar.startsWith(MEDIA_URL)) {
            return avatar;
        }

        String normalizedAvatar = avatar.startsWith("/") ? avatar.substring(1) : avatar;

        return MEDIA_URL + normalizedAvatar;
    }

    @jakarta.transaction.Transactional
    public RoomResponse createRoom( CreateRoomRequest request, User host) {

        // Create a new room
        Room room = new Room();

        room.setName(request.name());
        room.setDescription(request.description());

        // Assign authenticated user as host
        room.setHost(host);

        // Assign topics if provided
        Set<Topic> topics = new HashSet<>();

        if (request.topics() != null && !request.topics().isEmpty()) {

            topics.addAll(topicRepository.findAllById(request.topics()));

            if (topics.size() != new HashSet<>(request.topics()).size()) {
                throw new ResponseStatusException( HttpStatus.BAD_REQUEST, "One or more topic IDs are invalid.");
            }
        }

        room.setTopics(topics);

        // Save room
        Room savedRoom = roomRepository.save(room);

        // Return Django-compatible response
        return getRoomDetailsById(savedRoom.getId());
    }

    //Get all Room
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<RoomResponse> getAllRoomDetails(){
        List<Room> rooms = roomRepository.findAllByOrderByCreatedDesc();

        return rooms.stream().map(room -> getRoomDetailsById(room.getId())).toList();
    }

    // Update Room

    @Transactional
    public RoomResponse updateRoom(
            Long roomId,
            UpdateRoomRequest request,
            User authenticatedUser
    ){
        // 1. Find the room
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found."
                ));

        // 2. Verify room ownership
        if (room.getHost() == null ||
                !room.getHost().getId().equals(authenticatedUser.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not the host"
            );
        }

        // 3. Update name only if provided
        if (request.isNameProvided()) {
            room.setName(request.getName());
        }

        // 4. Update description only if provided
        if (request.isDescriptionProvided()) {
            room.setDescription(request.getDescription());
        }

        // 5. Update topics only if provided
        if (request.isTopicsProvided()) {

            Set<Topic> topics = new HashSet<>();

            if (request.getTopics() != null && !request.getTopics().isEmpty()) {

                topics.addAll(topicRepository.findAllById(request.getTopics()));

                if (topics.size() != new HashSet<>(request.getTopics()).size()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "One or more topic IDs are invalid."
                    );
                }
            }

            room.setTopics(topics);
        }

        // 6. Save updated room
        roomRepository.save(room);

        // 7. Return updated room response
        return getRoomDetailsById(roomId);
    }


    // Delete room

    @Transactional
    public void deleteRoom(Long roomId, User authenticatedUser){
        // 1. Find room
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found."
                ));

        // 2. Verify room ownership
        if (room.getHost() == null ||
                !room.getHost().getId().equals(authenticatedUser.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not the host"
            );
        }
        // 3. Delete all messages associated with this room
        messageRepository.deleteByRoomId(roomId);

        // 4. Delete room
        roomRepository.delete(room);
    }


    // Room participant

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<ParticipantResponse> getRoomParticipants(Long roomId) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found."
                ));

        return room.getParticipants().stream()
                .map(participant -> {

                    Role role = participant.getRole();

                    ParticipantResponse.RoleResponse roleResponse = role != null
                            ? new ParticipantResponse.RoleResponse(
                            role.getId(),
                            role.getName()
                    )
                            : null;

                    return new ParticipantResponse(
                            participant.getId(),
                            participant.getUsername(),
                            participant.getEmail(),
                            participant.getName(),
                            participant.getBio(),
                            participant.getAvatar(),
                            roleResponse,
                            Boolean.TRUE.equals(participant.getSuperuser()),
                            Boolean.TRUE.equals(participant.getActive())
                    );
                })
                .toList();
    }



}
