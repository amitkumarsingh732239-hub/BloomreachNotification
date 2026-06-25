package com.publish.Bloomreach_Notification.resolver;

import com.publish.Bloomreach_Notification.dto.AudienceDto;
import com.publish.Bloomreach_Notification.entity.User;
import com.publish.Bloomreach_Notification.enums.AudienceType;

import java.util.List;

public interface AudienceResolver {

    AudienceType getType();

    List<User> resolve(AudienceDto audience);
}