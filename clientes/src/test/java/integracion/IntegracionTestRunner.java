package integracion;

import com.intuit.karate.junit5.Karate;
import org.junit.jupiter.api.DisplayName;

@DisplayName("Pruebas de Integración - Clientes y Cuentas")
class IntegracionTest {
    
    @Karate.Test
    Karate testIntegracionClientesCuentas() {
        return Karate.run("classpath:integracion/clientes-cuentas-integracion.feature");
    }
}
