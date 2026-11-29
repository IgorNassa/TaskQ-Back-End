package uniamerica.tasksq_back_end.dto.request;

import jakarta.validation.constraints.NotNull;
import uniamerica.tasksq_back_end.entity.enums.UserProfile;

public record PerfilUpdateRequest(
        @NotNull UserProfile perfil
) {}
