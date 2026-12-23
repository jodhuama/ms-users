package ofju.usuarios.validation;

import jakarta.validation.Validation;
import jakarta.validation.executable.ExecutableValidator;
import ofju.usuarios.service.impl.UserAbsenceServiceImpl;
import ofju.usuarios.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MissingBodyTest {

    @Test
    void everyOperationWithBodyRejectsItWhenMissing() {
        ExecutableValidator validator = Validation.buildDefaultValidatorFactory().getValidator().forExecutables();
        int checked = 0;
        for (Object service : List.of(new UserAbsenceServiceImpl(), new UserServiceImpl())) {
            for (Method method : service.getClass().getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (!Modifier.isPublic(method.getModifiers()) || method.isSynthetic()
                        || List.of(types).stream().noneMatch(t -> t.getSimpleName().matches(".*(Input|Request)"))) {
                    continue;
                }
                checked++;
                assertTrue(validator.validateParameters(service, method, new Object[types.length]).stream()
                        .anyMatch(v -> UserRules.MSG_BODY.equals(v.getMessage())), method.getName());
            }
        }
        assertTrue(checked > 0);
    }
}
