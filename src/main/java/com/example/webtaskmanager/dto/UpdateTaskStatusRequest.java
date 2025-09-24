package com.example.webtaskmanager.dto;

import com.example.webtaskmanager.model.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
public class UpdateTaskStatusRequest {
    @NotNull(message = "Le statut est obligatoire")
    private TaskStatus status;

    @JsonCreator
    public UpdateTaskStatusRequest(@JsonProperty("status") String status) {
        try {
            this.status = TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            String validStatuses = Arrays.stream(TaskStatus.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Statut invalide. Les valeurs autorisées sont : " + validStatuses);
        }
    }
}
