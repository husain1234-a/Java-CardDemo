package com.carddemo.service;

import com.carddemo.dto.UserDto;
import com.carddemo.dto.UserListResponse;
import com.carddemo.dto.UserCreateRequest;
import com.carddemo.dto.UserUpdateRequest;
import com.carddemo.exception.UserNotFoundException;
import com.carddemo.exception.ValidationException;
import com.carddemo.model.User;
import com.carddemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User Management Service - Translates COBOL programs COUSR00C, COUSR01C, COUSR02C, COUSR03C
 * Handles user list, add, update, and delete operations
 */
@Service
@Transactional
public class UserManagementService {

    @Autowired
    private UserRepository userRepository;

    private static final int PAGE_SIZE = 10; // Matches COBOL screen size

    /**
     * Get paginated user list - Translates COUSR00C
     * @param startUserId Starting user ID for pagination
     * @param page Page number (0-based)
     * @return UserListResponse with pagination info
     */
    public UserListResponse getUserList(String startUserId, int page) {
        Pageable pageable = PageRequest.of(0, PAGE_SIZE);
        Page<User> userPage;

        if (startUserId != null && !startUserId.trim().isEmpty()) {
            userPage = userRepository.findUsersFromId(startUserId, pageable);
        } else {
            userPage = userRepository.findAllUsersOrdered(pageable);
        }

        List<UserDto> users = userPage.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        String firstUserId = users.isEmpty() ? null : users.get(0).getUserId();
        String lastUserId = users.isEmpty() ? null : users.get(users.size() - 1).getUserId();

        return new UserListResponse(
                users,
                page + 1, // Convert to 1-based for display
                userPage.hasNext(),
                userPage.hasPrevious(),
                firstUserId,
                lastUserId
        );
    }

    /**
     * Create new user - Translates COUSR01C
     * @param request User creation request
     * @return Success message
     */
    public String createUser(UserCreateRequest request) {
        validateUserCreateRequest(request);

        if (userRepository.existsByUserId(request.getUserId())) {
            throw new ValidationException("User ID already exist");
        }

        User user = new User();
        user.setUserId(request.getUserId());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(request.getPassword());
        user.setUserType(request.getUserType());

        userRepository.save(user);
        return "User " + request.getUserId() + " has been added";
    }

    /**
     * Get user by ID for update - Translates COUSR02C read operation
     * @param userId User ID to retrieve
     * @return UserDto
     */
    public UserDto getUserById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID can NOT be empty");
        }

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return convertToDto(user);
    }

    /**
     * Update user - Translates COUSR02C update operation
     * @param userId User ID to update
     * @param request User update request
     * @return Success message
     */
    public String updateUser(String userId, UserUpdateRequest request) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID can NOT be empty");
        }

        validateUserUpdateRequest(request);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        boolean modified = false;

        if (!request.getFirstName().equals(user.getFirstName())) {
            user.setFirstName(request.getFirstName());
            modified = true;
        }
        if (!request.getLastName().equals(user.getLastName())) {
            user.setLastName(request.getLastName());
            modified = true;
        }
        if (!request.getPassword().equals(user.getPassword())) {
            user.setPassword(request.getPassword());
            modified = true;
        }
        if (!request.getUserType().equals(user.getUserType())) {
            user.setUserType(request.getUserType());
            modified = true;
        }

        if (!modified) {
            throw new ValidationException("Please modify to update");
        }

        userRepository.save(user);
        return "User " + userId + " has been updated";
    }

    /**
     * Delete user - Translates COUSR03C
     * @param userId User ID to delete
     * @return Success message
     */
    public String deleteUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID can NOT be empty");
        }

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        userRepository.delete(user);
        return "User " + userId + " has been deleted";
    }

    /**
     * Validate user creation request - Matches COUSR01C validation logic
     */
    private void validateUserCreateRequest(UserCreateRequest request) {
        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            throw new ValidationException("First Name can NOT be empty");
        }
        if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
            throw new ValidationException("Last Name can NOT be empty");
        }
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            throw new ValidationException("User ID can NOT be empty");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new ValidationException("Password can NOT be empty");
        }
        if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
            throw new ValidationException("User Type can NOT be empty");
        }
    }

    /**
     * Validate user update request - Matches COUSR02C validation logic
     */
    private void validateUserUpdateRequest(UserUpdateRequest request) {
        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            throw new ValidationException("First Name can NOT be empty");
        }
        if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
            throw new ValidationException("Last Name can NOT be empty");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new ValidationException("Password can NOT be empty");
        }
        if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
            throw new ValidationException("User Type can NOT be empty");
        }
    }

    /**
     * Convert User entity to DTO
     */
    private UserDto convertToDto(User user) {
        return new UserDto(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUserType()
        );
    }
}