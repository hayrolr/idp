package com.eamrfid.tagcontrol.tcidp.service;

import com.eamrfid.tagcontrol.tcidp.model.User;
import com.eamrfid.tagcontrol.tcidp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Implements the UserDetailsService to load user data from the database.
 * Note: For TCIDP, we don't need to load roles/authorities, as its only job
 * is to verify the password. The roles are loaded by TCAUTH.
 */
@Service
public class JpaUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                true, true, true,
                Collections.emptyList() // Authorities are not needed here
        );
    }
}