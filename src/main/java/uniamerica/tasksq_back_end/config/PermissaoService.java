package uniamerica.tasksq_back_end.config;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uniamerica.tasksq_back_end.dto.request.UserUpdateRequest;
import uniamerica.tasksq_back_end.entity.Project;
import uniamerica.tasksq_back_end.entity.Task;
import uniamerica.tasksq_back_end.entity.User;
import uniamerica.tasksq_back_end.repository.ProjectRepository;
import uniamerica.tasksq_back_end.repository.TaskRepository;
import uniamerica.tasksq_back_end.repository.UserRepository;

@Component("permissao")
@RequiredArgsConstructor
public class PermissaoService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public boolean ehOProprioUsuario(Long usuarioId) {
        Long usuarioLogadoId = idUsuarioLogado();
        return usuarioLogadoId != null && usuarioLogadoId.equals(usuarioId);
    }

    @Transactional(readOnly = true)
    public boolean podeEditarUsuario(Long usuarioId, UserUpdateRequest dados) {
        if (!ehOProprioUsuario(usuarioId)) {
            return false;
        }
        return userRepository.findById(usuarioId)
                .map(usuario -> usuario.getCargo().getId().equals(dados.cargoId())
                        && usuario.getStatus() == dados.status())
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean ehDonoDoProjeto(Long projetoId) {
        return projectRepository.findById(projetoId)
                .map(this::ehDono)
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean podeCriarTarefa(Long criadorId, Long projetoId) {
        if (criadorId != null) {
            return ehOProprioUsuario(criadorId);
        }
        return projetoId == null || ehDonoDoProjeto(projetoId);
    }

    @Transactional(readOnly = true)
    public boolean podeAlterarTarefa(Long tarefaId) {
        if (tarefaId == null) {
            return true;
        }
        return taskRepository.findById(tarefaId)
                .map(tarefa -> ehCriador(tarefa) || ehDonoDoProjetoDaTarefa(tarefa))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean podeIniciarTarefa(Long tarefaId) {
        return taskRepository.findById(tarefaId)
                .map(tarefa -> ehResponsavel(tarefa) || ehCriador(tarefa) || ehDonoDoProjetoDaTarefa(tarefa))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean podeConcluirTarefa(Long tarefaId) {
        return taskRepository.findById(tarefaId)
                .map(tarefa -> tarefa.getProject() != null ? ehDonoDoProjetoDaTarefa(tarefa) : ehCriador(tarefa))
                .orElse(true);
    }

    private boolean ehDono(Project projeto) {
        return ehOProprioUsuario(projeto.getOwnerId());
    }

    private boolean ehDonoDoProjetoDaTarefa(Task tarefa) {
        return tarefa.getProject() != null && ehDono(tarefa.getProject());
    }

    private boolean ehCriador(Task tarefa) {
        return tarefa.getCreatorId() != null && ehOProprioUsuario(tarefa.getCreatorId().getId());
    }

    private boolean ehResponsavel(Task tarefa) {
        return tarefa.getAssigneeId() != null && ehOProprioUsuario(tarefa.getAssigneeId().getId());
    }

    private Long idUsuarioLogado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User usuario) {
            return usuario.getId();
        }
        return null;
    }
}
