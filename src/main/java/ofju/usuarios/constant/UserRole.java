package ofju.usuarios.constant;

import java.util.Set;



public final class UserRole {

    public static final String ANALISTA = "ANALISTA";
    public static final String SUPERVISOR = "SUPERVISOR";
    public static final String ASISTENTE = "ASISTENTE";
    public static final String CONTROLLER = "CONTROLLER";
    public static final String ADMINISTRADOR = "ADMINISTRADOR";

    public static final Set<String> ALL = Set.of(ANALISTA, SUPERVISOR, ASISTENTE, CONTROLLER, ADMINISTRADOR);

    private UserRole() {
    }
}
