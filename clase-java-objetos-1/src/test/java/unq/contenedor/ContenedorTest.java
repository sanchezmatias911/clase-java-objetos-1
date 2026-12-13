package unq.contenedor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import unq.exception.ContenedorException;
import unq.exception.TransporteException;
import unq.transporte.BarcazaFluvial;
import unq.transporte.CamionSemiRemolque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ContenedorTest {

    Contenedor DRY001;   // estándar: tara 2 + carga 18 = 20 tn
    Contenedor DRY002;   // estándar vacío (fábrica): 2 tn
    Contenedor DRY003;   // estándar liviano: tara 2 + carga 8 = 10 tn
    Contenedor REF001;   // reefer sobre cero (4.0°C, 10 kW/h): 20 tn
    Contenedor REF002;   // reefer congelado (-18.0°C, 15 kW/h): 20 tn

    CamionSemiRemolque semi;

    BarcazaFluvial barcaza;

    @BeforeEach
    void setUp() {
        DRY001 = ContenedorFactory.crearEstandar("DRY-001", 2, 18);
        DRY002 = ContenedorFactory.crearEstandarVacio("DRY-002");
        DRY003 = ContenedorFactory.crearEstandar("DRY-003", 2, 8);
        REF001 = ContenedorFactory.crearRefrigerado("REF-001", 3, 17, 4.0, 10);
        REF002 = ContenedorFactory.crearRefrigeradoCongelado("REF-002", 3, 17, 15);

        semi = new CamionSemiRemolque();
        barcaza = new BarcazaFluvial();
    }

    @Nested
    @DisplayName("Requerimientos 1")
    class Contenedores {

        @Test
        @DisplayName("Contenedores estándar bien creados")
        void contenedorEstandar() {
            // DRY-001: 2 + 18 = 20 tn -> 10.000 + (20 * 1.500) = 40.000
            assertEquals(20, DRY001.pesoTotal());
            assertEquals(40_000, DRY001.costoDiario());

            // DRY-002 (fábrica, vacío): 2 tn -> 10.000 + (2 * 1.500) = 13.000
            assertEquals(2, DRY002.pesoTotal());
            assertEquals(13_000, DRY002.costoDiario());

            // DRY-099: 3 + 28 = 31 tn, supera el máximo de 30 tn -> no puede crearse
            assertThrows(
                    ContenedorException.PesoExcedidoException.class,
                    () -> ContenedorFactory.crearEstandar("DRY-099", 3, 28)
            );
        }

        @Test
        @DisplayName("Contenedores refrigerados bien creados")
        void contenedorRefrigerados() {
            // REF-001: 3 + 17 = 20 tn -> 10.000 + (20 * 1.500) + (10 * 400) = 44.000
            assertEquals(20, REF001.pesoTotal());
            assertEquals(44_000, REF001.costoDiario());

            // REF-002: 3 + 17 = 20 tn -> 10.000 + (20 * 1.500) + (15 * 400) + 5.000 (criogénico) = 51.000
            assertEquals(20, REF002.pesoTotal());
            assertEquals(51_000, REF002.costoDiario());
        }
    }


    @Nested
    @DisplayName("Requerimientos 2")
    class Transportes {

        @Test
        @DisplayName("Escenario completo sobre Camión con Semirremolque")
        void testEscenarioCamionSemirremolque() {
            // 1. Vacío: 100 * (1.200 + 50 * 0) = 120.000
            assertEquals(120_000.0, semi.costoTraslado(100));

            // 2. Intenta cargar REF-001 -> rechazado por incompatibilidad (no admite refrigerados)
            assertThrows(TransporteException.RefrigeradoException.class, () -> semi.cargar(REF001));

            // 3. Carga DRY-001 (20 tn): (100 * 1.200) + 50 * 20) = 121000.000
            semi.cargar(DRY001);
            assertEquals(121000, semi.costoTraslado(100));

            // 4. Carga DRY-003 (10 tn): 2 contenedores y 30 tn -> 100 * (1.200 + 50 * 30) = 121500.000
            semi.cargar(DRY003);
            assertEquals(121500, semi.costoTraslado(100));

             // 5. Intenta cargar DRY-002 (2 tn) -> rechazado por exceso de cantidad (límite de 2 contenedores)
           assertThrows(TransporteException.CapacidadException.class, () -> semi.cargar(DRY002));

            // 6. Descarga DRY-003 -> queda con 1 contenedor (20 tn)
            semi.descargar(DRY003);
            assertEquals(121000, semi.costoTraslado(100));



            // 8. Intenta descargar DRY-003, que ya fue descargado -> rechazado por no estar cargado
            assertThrows(TransporteException.CargaNoEncontradaException.class, () -> semi.descargar(DRY003));
        }


        @Test
        @DisplayName("Escenario completo sobre Barcaza Fluvial")
        void testEscenarioBarcazaFluvial() {
            // 1. Carga DRY-001 (20 tn) y REF-002 (20 tn): 40 tn en total
            barcaza.cargar(DRY001);
            barcaza.cargar(REF002);

            // 2. Por 300 km: 80.000 + (40 * 20) = 80.800 (la distancia no influye en el costo)
            assertEquals(80_800.0, barcaza.costoTraslado(300));

            // 3. Por 1 km da el mismo costo
            assertEquals(80_800.0, barcaza.costoTraslado(1));
        }
    }
    @Nested
    @DisplayName("Requerimientos 3")
    class ViajesYMantenimiento {

        @BeforeEach
        void cargarCamion() {
            semi.cargar(DRY001);
        }

        @Test
        @DisplayName("Ciclo de desgaste, recargo por revisión y mantenimiento")
        void testCicloEstadosCamion() {
            // 1. Operativo: 100 * 1.200 + 50 * 20 = 121.000
            assertEquals(121000, semi.costoTraslado(100));

            // 2. Primer viaje: 400 km (acumula 400 km, sigue Operativo)
            semi.viajar(400);
            assertEquals(121000, semi.costoTraslado(100));

            // 3. Segundo viaje: 450 km (acumula 850 km, sigue Operativo)
            semi.viajar(450);
            assertEquals(121000, semi.costoTraslado(100));

            // 4. Tercer viaje: 300 km (acumula 1.150 km -> supera 1.000 km -> pasa a Requiere Revisión)
            semi.viajar(300);

            // 5. En Requiere Revisión: recargo del 15% -> 121.000 * 1.15 = 139.150
            assertEquals(139150.0, semi.costoTraslado(100));

            // 6. Distancia inválida (0 o negativa) -> lanza excepción
            assertThrows(TransporteException.DistanciaInvalidaException.class, () -> semi.viajar(0));
            assertThrows(TransporteException.DistanciaInvalidaException.class, () -> semi.viajar(-50));

            // 7. Va a taller: vuelve a Operativo con 0 km acumulados y sin recargo
            semi.irATaller();
            assertEquals(121000.0, semi.costoTraslado(100));
        }

        @Test
        @DisplayName("La barcaza viaja sin desgaste ni recargos")
        void testViajeBarcaza() {
            barcaza.cargar(DRY001); // 20 tn
            barcaza.viajar(2000);   // No acumula desgaste ni cambia de estado

            // Sigue cobrando lo mismo: 80.000 + (20 * 20) = 80.400
            assertEquals(80400.0, barcaza.costoTraslado(100));
        }
    }

}




