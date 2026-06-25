package com.publish.Bloomreach_Notification.repository;

import com.publish.Bloomreach_Notification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    List<User> findByGroupName(String groupName);

    List<User> findByRegion(String region);
}
