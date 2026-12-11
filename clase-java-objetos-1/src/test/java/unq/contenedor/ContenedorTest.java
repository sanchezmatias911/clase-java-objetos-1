package unq.contenedor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import unq.exception.ContenedorException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        @DisplayName("Contenedores estandard bien creados")
        void contenedorEstandar(){
            assertEquals(20,DRY001.pesoTotal());
            assertEquals(40000,DRY001.costoDiario());

            assertEquals(2,DRY002.pesoTotal());
            assertEquals(13000,DRY002.costoDiario());

            assertThrows(
                     ContenedorException.PesoExcedidoException.class,
                     () -> DRY003=ContenedorFactory.crearEstandar("DRY-003",2,40)
            );
        }

        @Test
        @DisplayName("Contenedores refrigerados bien creados")
        void contenedorRefrigerados(){
            assertEquals(20,REF001.pesoTotal());
            assertEquals(44000,REF001.costoDiario());

            assertEquals(20,REF002.pesoTotal());
            assertEquals(51000,REF002.costoDiario());


        }
    }

}
