package com.example.security.service;

import com.example.security.dto.UserResponse;
import com.example.security.model.Role;
import com.example.security.model.User;
import com.example.security.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    // ✅ Get all users
    public List<UserResponse> findAll() {
        return repo.findAll()
                .stream()
                .map(UserResponse::from)   // ✅ using from()
                .collect(Collectors.toList());
    }

    // ✅ REQUIRED METHOD (fixes your error)
    public Optional<UserResponse> promoteToAdmin(Long id) {
        return repo.findById(id).map(user -> {
            user.setRole(Role.ADMIN);   // change role to ADMIN
            repo.save(user);            // save updated user
            return UserResponse.from(user); // ✅ using from()
        });
    }
}
