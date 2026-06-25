package com.publish.Bloomreach_Notification.dto;

import com.publish.Bloomreach_Notification.enums.ChannelType;
import com.publish.Bloomreach_Notification.enums.Severity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateNotificationRequest {

    @NotBlank
    private String message;

    @NotNull
    private Severity severity;

    @NotBlank
    private String sourceService;

    @Valid
    @NotNull
    private AudienceDto audience;

    @NotEmpty
    private List<ChannelType> channels;

    private List<ActionDto> actions;
}
