package com.publish.Bloomreach_Notification.resolver;

import com.publish.Bloomreach_Notification.dto.AudienceDto;
import com.publish.Bloomreach_Notification.entity.User;
import com.publish.Bloomreach_Notification.enums.AudienceType;
import com.publish.Bloomreach_Notification.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserAudienceResolver implements AudienceResolver {

    private final UserRepository userRepository;

    @Override
    public AudienceType getType() {
        return AudienceType.USER;
    }

    @Override
    public List<User> resolve(AudienceDto audience) {
        UUID userId = UUID.fromString(audience.getValue());

        return userRepository.findById(userId)
                .map(List::of)
                .orElse(List.of());
    }
}
