package com.studybud;

import com.studybud.repository.*;
import com.studybud.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;



@SpringBootTest
class StudybudApplicationTests {

	@Test
	void contextLoads() {
	}

	@Autowired
	private RoleRepository roleRepository;

	@Test
	void shouldReadRolesFromDatabase() {
		var roles = roleRepository.findAll();

		System.out.println("Total roles found: " + roles.size());

		assertNotNull(roles);
	}

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private TopicRepository topicRepository;

	@Autowired
	private RoomRepository roomRepository;

	@Autowired
	private MessageRepository messageRepository;

	@Test
	void shouldReadAllEntitiesFromDatabase() {

		System.out.println("========== DATABASE TEST ==========");

		System.out.println("Roles: " + roleRepository.count());
		System.out.println("Users: " + userRepository.count());
		System.out.println("Topics: " + topicRepository.count());
		System.out.println("Rooms: " + roomRepository.count());
		System.out.println("Messages: " + messageRepository.count());

		System.out.println("===================================");
	}

	@Autowired
	private RoleService roleService;

	@Test
	void shouldGetAllRolesThroughService() {

		var roles = roleService.getAllRoles();

		System.out.println("========== ROLE SERVICE TEST ==========");

		roles.forEach(role -> {
			System.out.println("ID: " + role.getId());
			System.out.println("Name: " + role.getName());
			System.out.println("Description: " + role.getDescription());
			System.out.println("---------------------------------------");
		});

		assertEquals(2, roles.size());
	}


	@Autowired
	private TopicService topicService;

	@Test
	void shouldGetAllTopicsThroughService() {

		var topics = topicService.getAllTopics();

		System.out.println("========== TOPIC SERVICE TEST ==========");

		topics.forEach(topic -> {
			System.out.println(
					"ID: " + topic.id() +
							" | Name: " + topic.name()
			);
		});

		System.out.println("Total topics: " + topics.size());

		assertEquals(46, topics.size());
	}

	@Autowired
	private UserService userService;

	@Test
	void shouldGetUsersThroughService() {

		var users = userService.getAllUsers();

		System.out.println("========== USER SERVICE TEST ==========");

		System.out.println("Total users: " + users.size());

		assertNotNull(users);
		assertFalse(users.isEmpty());

		var user = userService.getUserById(1L);

		assertTrue(user.isPresent());

		System.out.println("User ID: " + user.get().getId());
		System.out.println("Username: " + user.get().getUsername());
	}

	@Autowired
	private RoomService roomService;

	@Test
	void shouldGetRoomsThroughService() {

		var rooms = roomService.getAllRooms();

		System.out.println("========== ROOM SERVICE TEST ==========");
		System.out.println("Total rooms: " + rooms.size());

		rooms.stream()
				.limit(10)
				.forEach(room ->
						System.out.println(
								"Room ID: " + room.getId()
										+ " | Name: " + room.getName()
						)
				);

		assertEquals(116, rooms.size());

		System.out.println("========================================");
	}
	@Autowired
	private MessageService messageService;

	@Test
	void shouldGetMessagesThroughService() {

		var messages = messageService.getAllMessages();

		System.out.println("========== MESSAGE SERVICE TEST ==========");
		System.out.println("Total messages: " + messages.size());

		assertEquals(18, messages.size());

		messages.stream()
				.limit(5)
				.forEach(message ->
						System.out.println(
								"Message ID: " + message.getId()
										+ " | Body: " + message.getBody()
						)
				);

		System.out.println("==========================================");
	}


	@Test
	@Transactional(readOnly = true)
	void shouldLoadUserRoleRelationship() {

		var users = userService.getAllUsers();

		System.out.println("========== USER-ROLE RELATIONSHIP TEST ==========");

		var userWithRole = users.stream()
				.filter(user -> user.getRole() != null)
				.findFirst();

		assertTrue(
				userWithRole.isPresent(),
				"No user with an assigned role was found"
		);

		var user = userWithRole.get();

		System.out.println("User ID: " + user.getId());
		System.out.println("Username: " + user.getUsername());
		System.out.println("Role ID: " + user.getRole().getId());
		System.out.println("Role Name: " + user.getRole().getName());

		assertNotNull(user.getRole().getName());

		System.out.println("=================================================");
	}

	@Test
	@Transactional(readOnly = true)
	void shouldLoadRoomRelationships() {

		var rooms = roomService.getAllRooms();

		var roomWithHost = rooms.stream()
				.filter(room -> room.getHost() != null)
				.findFirst();

		assertTrue(roomWithHost.isPresent(), "No room with host found");

		var room = roomWithHost.get();

		System.out.println("========== ROOM RELATIONSHIP TEST ==========");

		System.out.println("Room ID: " + room.getId());
		System.out.println("Room Name: " + room.getName());

		System.out.println("Host: " + room.getHost().getUsername());

		System.out.println("Topics:");
		room.getTopics().forEach(topic ->
				System.out.println(topic.getId() + " - " + topic.getName())
		);

		System.out.println("Participants count: " + room.getParticipants().size());

		System.out.println("============================================");

		assertNotNull(room.getHost());
		assertNotNull(room.getTopics());
		assertNotNull(room.getParticipants());
	}


	@Test
	@Transactional(readOnly = true)
	void shouldLoadMessageRelationships() {

		var messages = messageService.getAllMessages();

		var messageWithRelations = messages.stream()
				.filter(message ->
						message.getUser() != null &&
								message.getRoom() != null
				)
				.findFirst();

		assertTrue(
				messageWithRelations.isPresent(),
				"No message with both user and room found"
		);

		var message = messageWithRelations.get();

		System.out.println("========== MESSAGE RELATIONSHIP TEST ==========");

		System.out.println("Message ID: " + message.getId());
		System.out.println("Message Body: " + message.getBody());

		System.out.println("User ID: " + message.getUser().getId());
		System.out.println("Username: " + message.getUser().getUsername());

		System.out.println("Room ID: " + message.getRoom().getId());
		System.out.println("Room Name: " + message.getRoom().getName());

		System.out.println("================================================");

		assertNotNull(message.getUser());
		assertNotNull(message.getRoom());
	}
	@Test
	void shouldFindUserByEmail() {

		var user = userRepository.findByEmail(
				"mhsakib@gmail.com"
		);

		assertTrue(user.isPresent());

		System.out.println("========== EMAIL LOOKUP TEST ==========");
		System.out.println("Username: " + user.get().getUsername());
		System.out.println("Email: " + user.get().getEmail());
		System.out.println("Active: " + user.get().getActive());
		System.out.println("========================================");
	}


}
