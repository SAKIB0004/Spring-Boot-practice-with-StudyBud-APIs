package com.studybud.service;

import com.studybud.dto.response.MessageResponse;
import com.studybud.dto.request.CreateMessageRequest;
import com.studybud.entity.Message;
import com.studybud.entity.Room;
import com.studybud.entity.User;
import com.studybud.repository.MessageRepository;
import com.studybud.repository.RoomRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;


@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;

    public MessageService(
            MessageRepository messageRepository,
            RoomRepository roomRepository
    ) {
        this.messageRepository = messageRepository;
        this.roomRepository = roomRepository;
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Optional<Message> getMessageById(Long id) {
        return messageRepository.findById(id);
    }

    // GET messages by room ID
    public List<MessageResponse> getMessagesByRoomId(Long roomId) {

        // Verify room exists
        if (!roomRepository.existsById(roomId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Room not found."
            );
        }

        List<Message> messages =
                messageRepository.findByRoomIdOrderByCreatedDesc(roomId);

        return messages.stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getUser().getId(),
                        message.getRoom().getId(),
                        message.getBody(),
                        message.getUpdated(),
                        message.getCreated()
                ))
                .toList();
    }


    // Create message in a room
    @Transactional
    public MessageResponse createMessage(
            Long roomId,
            CreateMessageRequest request,
            User authenticatedUser
    ) {

        // 1. Find room
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found."
                ));

        // 2. Create message
        Message message = new Message();
        message.setBody(request.body());
        message.setUser(authenticatedUser);
        message.setRoom(room);

        Message savedMessage = messageRepository.save(message);

        // 3. Add author to room participants
        room.getParticipants().add(authenticatedUser);

        // 4. Return response
        return new MessageResponse(
                savedMessage.getId(),
                authenticatedUser.getId(),
                room.getId(),
                savedMessage.getBody(),
                savedMessage.getUpdated(),
                savedMessage.getCreated()
        );
    }


    // Delete message from a room
    @Transactional
    public void deleteMessage(
            Long roomId,
            Long messageId,
            User authenticatedUser
    ) {

        // 1. Find room
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found."
                ));

        // 2. Find message belonging to this room
        Message message = messageRepository.findById(messageId)
                .filter(m -> m.getRoom().getId().equals(roomId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Message not found."
                ));

        // 3. Check deletion permission
        boolean isMessageAuthor = message.getUser().getId().equals(authenticatedUser.getId());

        boolean isRoomHost = room.getHost() != null && room.getHost().getId().equals(authenticatedUser.getId());

        if (!isMessageAuthor && !isRoomHost) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not allowed to delete this message."
            );
        }

        // 4. Delete message
        messageRepository.delete(message);
    }


    @Transactional(readOnly = true)
    public List<MessageResponse> getRecentActivities() {
        return messageRepository.findTop10ByOrderByCreatedDesc()
                .stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getUser().getId(),
                        message.getRoom().getId(),
                        message.getBody(),
                        message.getUpdated(),
                        message.getCreated()
                ))
                .toList();
    }

}