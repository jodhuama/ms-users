package ofju.usuarios.validation;

public final class UserRules {

    public static final String NOT_BLANK = "^(?!\\s*$)[\\s\\S]*$";

    public static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    public static final String ROLE = "ANALISTA|SUPERVISOR|ASISTENTE|CONTROLLER|ADMINISTRADOR";

    public static final String SEARCH = "^(?!\\s*$)[\\s\\S]{1,100}$";

    public static final String MSG_BODY = "Los datos de la solicitud son obligatorios.";
    public static final String MSG_USER_ID = "La matrícula es obligatoria (máximo 20 caracteres).";
    public static final String MSG_FULL_NAME = "El nombre completo es obligatorio (máximo 200 caracteres).";
    public static final String MSG_EMAIL = "El correo no tiene un formato válido.";
    public static final String MSG_ROLE = "El rol no es válido. Valores permitidos: ANALISTA, SUPERVISOR, ASISTENTE, CONTROLLER, ADMINISTRADOR.";
    public static final String MSG_TEAM = "El equipo es obligatorio (máximo 100 caracteres).";
    public static final String MSG_SPECIALTY = "La especialidad supera 100 caracteres.";
    public static final String MSG_SIGNATURE_REF = "La referencia de firma supera 200 caracteres.";
    public static final String MSG_ABSENCE_REQUIRED = "Cada ausencia requiere fecha de inicio y de fin.";
    public static final String MSG_ABSENCE_ORDER = "La fecha de fin de una ausencia no puede ser anterior a la de inicio.";
    public static final String MSG_ABSENCE_REASON = "El motivo de la ausencia supera 200 caracteres.";
    public static final String MSG_SEARCH = "La búsqueda debe tener entre 1 y 100 caracteres.";
    public static final String MSG_LIMIT = "El límite debe estar entre 1 y 50.";
    public static final String MSG_OFFSET = "El desplazamiento debe estar entre 0 y 10000.";

    private UserRules() {
    }
}
