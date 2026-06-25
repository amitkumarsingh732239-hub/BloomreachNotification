package com.publish.Bloomreach_Notification.resolver;

import com.publish.Bloomreach_Notification.dto.AudienceDto;
import com.publish.Bloomreach_Notification.entity.User;
import com.publish.Bloomreach_Notification.enums.AudienceType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AudienceResolverFactory {

    private final Map<AudienceType, AudienceResolver> resolverMap;

    public AudienceResolverFactory(List<AudienceResolver> resolvers) {
        this.resolverMap = resolvers.stream()
                .collect(Collectors.toMap(
                        AudienceResolver::getType,
                        Function.identity()
                ));
    }

    public List<User> resolve(AudienceDto audience) {
        AudienceResolver resolver = resolverMap.get(audience.getType());

        if (resolver == null) {
            throw new IllegalArgumentException("Unsupported audience type: " + audience.getType());
        }

        return resolver.resolve(audience);
    }
}