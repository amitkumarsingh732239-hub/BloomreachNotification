package com.publish.Bloomreach_Notification.resolver;

import com.publish.Bloomreach_Notification.dto.AudienceDto;
import com.publish.Bloomreach_Notification.entity.User;
import com.publish.Bloomreach_Notification.enums.AudienceType;
import com.publish.Bloomreach_Notification.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GroupAudienceResolver implements AudienceResolver {

    private final UserRepository userRepository;

    @Override
    public AudienceType getType() {
        return AudienceType.GROUP;
    }

    @Override
    public List<User> resolve(AudienceDto audience) {
        return userRepository.findByGroupName(audience.getValue());
    }
}