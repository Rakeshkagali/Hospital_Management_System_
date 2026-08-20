package com.hms.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.hms.exception.BusinessException;

import com.hms.entity.*;
import com.hms.repository.EmpRepo;
import com.hms.security.Role;

@Service
public class UserService implements UserDetailsService, UserDetailsPasswordService {
    @Autowired
    private EmpRepo repo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void addUser(User u){
		if (repo.existsByUserNameIgnoreCase(u.getUserName())) {
			throw new BusinessException("Username is already registered");
		}
		if (repo.existsByEmailIgnoreCase(u.getEmail())) {
			throw new BusinessException("Email address is already registered");
		}
        u.setRole(Role.PATIENT);
        if (u.getPassword() != null && !u.getPassword().startsWith("$2")) {
            u.setPassword(passwordEncoder.encode(u.getPassword()));
        }
        repo.save(u);
    }

    public User findByUserName(String userName) {
        return repo.findByUserName(userName);
    }

    public String getDisplayName(String userName) {
        User user = findByUserName(userName);
        return user.getfullName() == null || user.getfullName().isBlank() ? user.getUserName() : user.getfullName();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repo.findByUserName(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        Role role = resolveRole(user);
        return org.springframework.security.core.userdetails.User.withUsername(user.getUserName())
                .password(user.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_" + role.name()))
                .build();
    }

    @Override
    public UserDetails updatePassword(UserDetails userDetails, String newPassword) {
        User user = repo.findByUserName(userDetails.getUsername());
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        user.setPassword(newPassword);
        repo.save(user);
        return loadUserByUsername(user.getUserName());
    }

    private Role resolveRole(User user) {
        if (user.getRole() != null) {
            return user.getRole();
        }
        try {
            return Role.valueOf(user.getDesignation().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ex) {
            return Role.PATIENT;
        }
    }
}
