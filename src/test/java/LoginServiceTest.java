
import com.minimarket.app.servicio.LoginService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {

    @Test
    void loginCorrecto() {
        LoginService login = new LoginService();
        assertTrue(login.validarLogin("admin", "1234"));
    }

    @Test
    void loginIncorrecto() {
        LoginService login = new LoginService();
        assertFalse(login.validarLogin("admin", "0000"));
    }
}
