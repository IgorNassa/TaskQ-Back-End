package uniamerica.tasksq_back_end.dto.response;

public record UsuarioDiretorioResponse(
    Long id,
    String nome,
    String cargo,
    String urlAvatar
) {}
