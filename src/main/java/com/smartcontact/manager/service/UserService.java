package com.smartcontact.manager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartcontact.manager.domain.entity.User;
import com.smartcontact.manager.dto.UserRegisterRequest;
import com.smartcontact.manager.dto.UserResponse;
import com.smartcontact.manager.exception.DuplicateContactException;
import com.smartcontact.manager.mapper.Mappers;
import com.smartcontact.manager.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(UserRegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateContactException("Email already in use");
        }
        User u = new User();
        u.setEmail(req.getEmail());
        u.setFullName(req.getName());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u = userRepository.save(u);
        return Mappers.toUserResponse(u);
    }
}
