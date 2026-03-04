
import com.minimarket.app.servicio.InventarioService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventarioServiceTest {

    @Test
    void registrarProductoDebeAgregarAlInventario() {
        InventarioService inventario = new InventarioService();

        inventario.registrarProducto("Arroz");

        assertEquals(1, inventario.obtenerProductos().size());
        assertTrue(inventario.obtenerProductos().contains("Arroz"));
    }
}
