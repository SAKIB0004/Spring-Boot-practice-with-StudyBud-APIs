package com.studybud.controller;

import com.studybud.entity.User;
import com.studybud.dto.response.RoomResponse;
import com.studybud.dto.response.ParticipantResponse;
import com.studybud.dto.request.CreateRoomRequest;
import com.studybud.dto.request.UpdateRoomRequest;
import com.studybud.service.RoomService;
import com.studybud.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;

import jakarta.validation.Valid;

import java.util.List;


@RestController
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;
    private final UserRepository userRepository;

    public RoomController(
            RoomService roomService,
            UserRepository userRepository) {
        this.roomService = roomService;
        this.userRepository = userRepository;
    }

    // GET /rooms/{id}/
    @GetMapping({"/{id}/"})
    public ResponseEntity<RoomResponse> getRoom(@PathVariable Long id) {
        RoomResponse room = roomService.getRoomDetailsById(id);

        return ResponseEntity.ok(room);
    }

    @PostMapping("/")
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody CreateRoomRequest request, Authentication authentication) {

        User host = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authentication required."
                ));

        RoomResponse room = roomService.createRoom(request, host);

        return ResponseEntity.status(HttpStatus.CREATED).body(room);
    }

    @GetMapping({"/"})
    public ResponseEntity<List<RoomResponse>> getAllRooms(){
        List<RoomResponse> rooms = roomService.getAllRoomDetails();

        return ResponseEntity.ok(rooms);
    }

    // PATCH /rooms/{id}/update/
    @PatchMapping("/{id}/update/")
    public ResponseEntity<RoomResponse> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoomRequest request,
            Authentication authentication
    ){
        User authenticatedUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authentication required."
        ));

        RoomResponse updateRoom = roomService.updateRoom(id, request, authenticatedUser);

        return ResponseEntity.ok(updateRoom);
    }


    @DeleteMapping("/{id}/delete/")
    public ResponseEntity<Void> deleteRoom(
        @PathVariable Long id,
        Authentication authentication
    ){
        User authenticatedUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required."
                ));

        roomService.deleteRoom(id, authenticatedUser);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/participants/")
    public ResponseEntity<List<ParticipantResponse>> getRoomParticipants(
            @PathVariable Long id) {

        List<ParticipantResponse> participants =
                roomService.getRoomParticipants(id);

        return ResponseEntity.ok(participants);
    }
}
