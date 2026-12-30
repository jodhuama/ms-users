package ofju.usuarios.openapi;

import ofju.usuarios.security.CurrentUser;
import org.eclipse.microprofile.openapi.OASFactory;
import org.eclipse.microprofile.openapi.OASFilter;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.PathItem;
import org.eclipse.microprofile.openapi.models.media.Schema;
import org.eclipse.microprofile.openapi.models.parameters.Parameter;

import java.util.ArrayList;
import java.util.List;

public class DevOpenApiFilter implements OASFilter {

    private static final String SESSION_PATH = "/users/sessions/retrieve";

    @Override
    public void filterOpenAPI(OpenAPI openAPI) {
        if (openAPI == null) {
            return;
        }
        if (openAPI.getComponents() != null && openAPI.getComponents().getParameters() != null) {
            openAPI.getComponents().getParameters().values().stream()
                    .filter(parameter -> parameter.getIn() == Parameter.In.HEADER)
                    .forEach(parameter -> parameter.setRequired(Boolean.FALSE));
        }
        PathItem session = openAPI.getPaths() == null ? null : openAPI.getPaths().getPathItem(SESSION_PATH);
        if (session == null || session.getGET() == null) {
            return;
        }
        List<Parameter> parameters = new ArrayList<>();
        parameters.add(OASFactory.createParameter().name(CurrentUser.HEADER).in(Parameter.In.HEADER).required(Boolean.TRUE)
                .description("Matrícula del usuario de la sesión.")
                .schema(OASFactory.createSchema().addType(Schema.SchemaType.STRING)));
        if (session.getGET().getParameters() != null) {
            parameters.addAll(session.getGET().getParameters());
        }
        session.getGET().setParameters(parameters);
    }
}
