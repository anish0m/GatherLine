package com.example.social.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.social.dto.PublicUserResponse;
import com.example.social.dto.UserRegistrationRequest;
import com.example.social.dto.UserRegistrationResponse;
import com.example.social.entity.User;
import com.example.social.exception.DuplicateUserException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.UserRepository;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserRegistrationResponse register(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateUserException("Email is already registered");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUserException("Username is already registered");
        }

        User user = new User(
                request.name(),
                request.email(),
                request.username(),
                passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);
        return new UserRegistrationResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getUsername());
    }

    @Transactional(readOnly = true)
    public PublicUserResponse findPublicUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return new PublicUserResponse(user.getId(), user.getName(), user.getUsername());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities("USER")
                .build();
    }

    @Transactional(readOnly = true)
    public PublicUserResponse findCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new UserNotFoundException(username));

        return new PublicUserResponse(user.getId(), user.getName(), user.getUsername());
    }
}
