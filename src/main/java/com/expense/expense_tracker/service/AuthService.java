package com.expense.expense_tracker.service;

import com.expense.expense_tracker.dto.UserRegisterRequest;
import com.expense.expense_tracker.dto.UserResponse;
import com.expense.expense_tracker.entity.User;
import com.expense.expense_tracker.exception.DuplicateResourceException;
import com.expense.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(UserRegisterRequest request) {

        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        try {
            User user = userRepository.saveAndFlush(
                    new User(email, passwordEncoder.encode(request.password()))
            );

            return new UserResponse(user.getId(), user.getEmail());

        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Email is already registered");
        }
    }
}
