package ofju.usuarios.client;

import java.util.List;
import java.util.Map;

public interface OpenCasesGateway {

    List<OpenCase> findOpenCases(String userId);

    int countOpenCasesOrZero(String userId);

    Map<String, Integer> countOpenCasesByUserOrEmpty();
}
