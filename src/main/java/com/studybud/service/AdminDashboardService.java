package com.studybud.service;

import com.studybud.dto.response.AdminDashboardResponse;
import com.studybud.entity.Room;
import com.studybud.entity.User;
import com.studybud.repository.RoomRepository;
import com.studybud.repository.TopicRepository;
import com.studybud.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final TopicRepository topicRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            RoomRepository roomRepository,
            TopicRepository topicRepository
    ) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.topicRepository = topicRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {

        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countActiveUsers();
        long inactiveUsers = userRepository.countInactiveUsers();

        long totalRooms = roomRepository.count();
        long totalTopics = topicRepository.count();

        List<AdminDashboardResponse.RecentUser> recentUsers =
                userRepository.findTop5ByOrderByDateJoinedDesc()
                        .stream()
                        .map(user -> new AdminDashboardResponse.RecentUser(
                                user.getId(),
                                user.getName(),
                                user.getEmail(),
                                user.getDateJoined()
                        ))
                        .toList();

        List<AdminDashboardResponse.RecentRoom> recentRooms =
                roomRepository.findTop5ByOrderByCreatedDesc()
                        .stream()
                        .map(room -> new AdminDashboardResponse.RecentRoom(
                                room.getId(),
                                room.getName(),
                                room.getCreated()
                        ))
                        .toList();

        return new AdminDashboardResponse(
                totalUsers,
                activeUsers,
                inactiveUsers,
                totalRooms,
                totalTopics,
                recentUsers,
                recentRooms
        );
    }
}