package unq.contenedor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ContenedorTest {

    Contenedor DRY001;
    Contenedor DRY002;
    Contenedor DRY003;
    Contenedor REF001;
    Contenedor REF002;

    @BeforeEach
    void setUp(){
        DRY001 = ContenedorFactory.crearEstandar("DRY-001",2,18);
        DRY002 = ContenedorFactory.crearEstandarVacio("DRY-002");
        REF001 = ContenedorFactory.crearRefrigerado("REF-001",3,17,4.0,10);
        REF002 = ContenedorFactory.crearRefrigeradoCongelado("REF-002",3,17,15);
    }

    @Nested
    @DisplayName("REquerimientos 1")
     class Contenedores{
        @Test
        void comprobamosContenedores(){
            assertEquals(20,DRY001.pesoTotal());
        }
    }

}
