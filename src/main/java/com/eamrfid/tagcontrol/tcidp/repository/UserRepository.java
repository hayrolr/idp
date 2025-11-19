package com.eamrfid.tagcontrol.tcidp.repository;

import com.eamrfid.tagcontrol.tcidp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    @Query("select u from User u where lower(username) = lower(:username)")
    Optional<User> findByUsername(String username);
}