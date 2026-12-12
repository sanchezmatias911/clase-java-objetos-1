package unq.contenedor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import unq.exception.ContenedorException;
import unq.exception.TransporteException;
import unq.transporte.CamionRefrigerado;
import unq.transporte.CamionSemiRemolque;
import unq.transporte.TransporteFluvial;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ContenedorTest {

    Contenedor DRY001;
    Contenedor DRY002;
    Contenedor DRY003;
    Contenedor REF001;
    Contenedor REF002;

     CamionSemiRemolque semi;
     CamionRefrigerado bitren;
     TransporteFluvial barcaza;

    @BeforeEach
    void setUp(){
        DRY001 = ContenedorFactory.crearEstandar("DRY-001",2,18);
        DRY002 = ContenedorFactory.crearEstandarVacio("DRY-002");
        REF001 = ContenedorFactory.crearRefrigerado("REF-001",3,17,4.0,10);
        REF002 = ContenedorFactory.crearRefrigeradoCongelado("REF-002",3,17,15);

        semi = new CamionSemiRemolque();
        bitren = new CamionRefrigerado();
        barcaza = new TransporteFluvial();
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

    @Nested
    @DisplayName("Requerimientos 2")
    class Transportes{
        @Test
        @DisplayName("Escenario completo sobre Camión con Semirremolque")
        void testEscenarioCamionSemirremolque() {
            // 1. Vacío, costo por 100 km = 120.000
            assertEquals(120_000.0, semi.costoTraslado(100), 0.01);

            // 2. Intenta cargar REF-001 -> rechazado por incompatibilidad
            assertThrows(TransporteException.RefrigeradoException.class, () -> semi.cargar(REF001));

            // 3. Carga DRY-001 (20 tn) -> costo por 100 km = 220.000
            semi.cargar(DRY001);
            assertEquals(220_000.0, semi.costoTraslado(100), 0.01);

            // 4. Carga DRY-003 (10 tn) -> 2 contenedores, 30 tn -> costo por 100 km = 270.000
            semi.cargar(DRY003);
            assertEquals(270_000.0, semi.costoTraslado(100), 0.01);

            // 5. Intenta cargar DRY-002 (2 tn) -> rechazado por exceso de capacidad (límite de 2 contenedores)
            assertThrows(TransporteException.CapacidadException.class, () -> semi.cargar(DRY002));

            // 6. Descarga DRY-003 -> queda con 1 contenedor (20 tn)
            semi.descargar(DRY003);

            assertEquals(220_000.0, semi.costoTraslado(100), 0.01);



            // 8. Intenta descargar DRY-003 nuevamente -> rechazado por no estar cargado
            assertThrows(TransporteException.CargaNoEncontradaException.class, () -> semi.descargar(DRY003));


        }

        @Test
        @DisplayName("Escenario completo sobre Camión Bitren Refrigerado")
        void testEscenarioCamionBitrenRefrigerado() {
            // 1. Carga DRY-001 (20 tn), sin refrigerados -> 100 * (1800 + 40 * 20) = 260.000
            bitren.cargar(DRY001);
            assertEquals(260_000.0, bitren.costoTraslado(100), 0.01);

            // 2. Carga REF-001 (20 tn), total 40 tn + generador (15.000) -> 355.000
            bitren.cargar(REF001);
            assertEquals(355_000.0, bitren.costoTraslado(100), 0.01);

            // 3. Carga REF-002 (20 tn) -> llega justo a 60 tn y 3 contenedores
            bitren.cargar(REF002);


            // Intenta cargar DRY-003 (10 tn) -> rechazado por exceso de capacidad (peso y cantidad)
            assertThrows(TransporteException.CapacidadException.class, () -> bitren.cargar(DRY003));
        }

        @Test
        @DisplayName("Escenario completo sobre Barcaza Fluvial")
        void testEscenarioBarcazaFluvial() {
            // 1. Carga DRY-001 (20 tn) y REF-002 (20 tn) -> total 40 tn
            barcaza.cargar(DRY001);
            barcaza.cargar(REF002);
            // 2. Costo por 300 km
            // Nota: el escenario de prueba indica $170.800 (80.000 + 300*300 + 40*20)
            assertEquals(170_800.0, barcaza.costoTraslado(300), 0.01);

            // 3. Traslado de distancia 0 km en cualquier unidad resulta en $0
            assertEquals(0.0, barcaza.costoTraslado(0), 0.01);
            assertEquals(0.0, semi.costoTraslado(0), 0.01);
            assertEquals(0.0, bitren.costoTraslado(0), 0.01);
        }

        @Test
        @DisplayName("Las excepciones de carga pertenecen a la misma familia TransporteException")
        void testJerarquiaExcepciones() {
            assertThrows(TransporteException.class, () -> semi.cargar(REF001));
            assertThrows(TransporteException.class, () -> semi.descargar(REF002));
        }
    }
    }




