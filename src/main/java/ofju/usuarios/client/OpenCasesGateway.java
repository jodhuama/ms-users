package ofju.usuarios.client;

import java.util.List;

public interface OpenCasesGateway {
    List<OpenCase> openCasesOf(String userId);
}
