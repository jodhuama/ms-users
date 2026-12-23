package ofju.usuarios.constant;

import java.util.List;
import java.util.Map;

public record RoleAccess(List<String> modules, List<String> permissions) {

    private static final RoleAccess NONE = new RoleAccess(List.of(), List.of());

    private static final Map<String, RoleAccess> BY_ROLE = Map.of(
            UserRole.ANALISTA, new RoleAccess(
                    List.of("INICIO", "ORDENES_JUDICIALES", "RASTREOS", "OTRAS_UNIDADES", "CARTAS",
                            "REPORTES", "INDICADORES", "VALIDACION_ASISTIDA"),
                    List.of("CONSULTAR_ORDENES", "VER_CASOS_ASIGNADOS")),
            UserRole.SUPERVISOR, new RoleAccess(
                    List.of("INICIO", "ORDENES_JUDICIALES", "RASTREOS", "OTRAS_UNIDADES", "CARTAS", "CATALOGOS",
                            "ADMINISTRACION", "REPORTES", "INDICADORES", "VALIDACION_ASISTIDA"),
                    List.of("CONSULTAR_ORDENES", "VER_TODOS_LOS_CASOS", "REVISAR_RASTREOS", "REVISAR_CARTAS",
                            "EDITAR_CATALOGOS", "EDITAR_PARAMETROS", "DERIVAR_ORDENES", "EDITAR_CALENDARIO",
                            "ADMINISTRAR_ACCESOS", "CONFIGURAR_CAPACIDADES")));

    public static RoleAccess of(String role) {
        return role == null ? NONE : BY_ROLE.getOrDefault(role, NONE);
    }
}
