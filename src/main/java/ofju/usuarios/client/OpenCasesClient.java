package ofju.usuarios.client;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class OpenCasesClient implements OpenCasesGateway {

    @Override
    public List<OpenCase> openCasesOf(String userId) {
        return List.of();
    }
}
