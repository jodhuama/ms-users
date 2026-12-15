package ofju.usuarios.client;

import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.dto.UserDtos.OpenCase;

import java.util.List;





@ApplicationScoped
public class OpenCasesClient {

    public List<OpenCase> openCasesOf(String userId) {
        return List.of();
    }
}
