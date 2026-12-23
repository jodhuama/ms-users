package ofju.usuarios.client;

import java.util.List;
import java.util.Map;

public interface OpenCasesGateway {
    List<OpenCase> openCasesOf(String userId);

    int workloadOf(String userId);

    Map<String, Integer> workloadByUser();
}
