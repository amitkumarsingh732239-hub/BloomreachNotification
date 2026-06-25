package com.publish.Bloomreach_Notification.dto;

import com.publish.Bloomreach_Notification.enums.AudienceType;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class AudienceDto {

    @NotNull
    private AudienceType type;
    // For USER/GROUP
    private String value;
    // For LABEL, example: key=region, value=EU
    private String key;
}
