package com.mikkito.administrator.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.dto.CreateUserRequest;
import com.mikkito.administrator.dto.UserFilterDto;
import com.mikkito.administrator.dto.UserImportRow;
import com.mikkito.administrator.dto.UserListItemDto;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.entity.UserRole;
import com.mikkito.administrator.mapper.UserMapper;
import com.mikkito.administrator.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDuplicateService duplicateService;

    @Override
    @Transactional(readOnly = true)
    public Page<UserListItemDto> findUsers(
            UserFilterDto filter,
            Pageable pageable
    ) {
        return userRepository
                .findAll(UserSpecifications.byFilter(filter), pageable)
                .map(UserMapper::toListItem);
    }

    @Override
    @Transactional
    public UUID createUser(CreateUserRequest request) {

    	duplicateService.checkDuplicate(
                request.email(),
                request.tgId(),
                request.phoneNumber()
        );
    	
        User user = User.builder()
                .id(UUID.randomUUID())
                .lastName(request.lastName())
                .firstName(request.firstName())
                .middleName(request.middleName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .tgName(request.tgName())
                .tgId(request.tgId())
                .role(request.role())
                .direction(request.direction())
                .applicationRevoked(false)
                .activeAt(OffsetDateTime.now())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        userRepository.save(user);
        return user.getId();
    }

    @Override
    public void changeRole(UUID userId, UserRole role) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + userId)
                );

        user.setRole(role);
        user.setUpdatedAt(OffsetDateTime.now());
    }
    
    public void createFromImport(UserImportRow dto) {

        User user = new User();
        String[] name = dto.getFullName().split(" ");
        user.setFirstName(name[0]);
        if (name.length == 3) {
        	user.setMiddleName(name[1]);
        	user.setLastName(name[2]);
        } else {
        	user.setLastName(name[1]);
        }
        user.setEmail(dto.getEmail());
        user.setTgId(dto.getTgId());
        user.setTgName(dto.getTgName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(UserRole.valueOf(dto.getRole().toUpperCase()));
        user.setDirection(dto.getDirection());

        userRepository.save(user);
    }
}