package com.studybud.controller.admin;

import com.studybud.dto.request.CreateAdminRoomRequest;
import com.studybud.dto.response.AdminRoomListResponse;
import com.studybud.dto.response.AdminRoomResponse;
import com.studybud.service.AdminRoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminRoomController {

    private final AdminRoomService adminRoomService;

    public AdminRoomController(AdminRoomService adminRoomService) {
        this.adminRoomService = adminRoomService;
    }

    @GetMapping("/rooms/")
    public ResponseEntity<AdminRoomListResponse> getAdminRooms(
            @RequestParam(required = false) String room,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String host,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer limit
    ) {
        AdminRoomListResponse response =
                adminRoomService.getPaginatedAdminRooms(
                        room,
                        topic,
                        host,
                        cursor,
                        limit
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-room/")
    public ResponseEntity<AdminRoomResponse> createRoom(
            @RequestBody CreateAdminRoomRequest request
    ) {
        AdminRoomResponse response = adminRoomService.createRoom(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}