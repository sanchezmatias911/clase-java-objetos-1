# Terminal Portuaria Río de la Plata — Logística y Transporte de Cargas

## Contexto y Objetivos de la Clase

Este ejercicio está diseñado como puente entre **Programación con Objetos 1** y **Programación con Objetos 2**. El objetivo es modelar el dominio de una terminal portuaria y empresa de transporte en Buenos Aires aplicando **TDD (Test-Driven Development)** con tests jerárquicos (`@Nested` en JUnit 5), evolucionando el diseño de forma incremental mediante refactorizaciones.

A lo largo de las etapas se trabajarán los siguientes conceptos de Java y diseño orientado a objetos:

* **Inmutabilidad (`final`) y Constantes (`static final`):** Proteger la identidad y las reglas de negocio invariantes de las entidades.

* **Herencia, Clases Abstractas y Patrón *Template Method*:** Definir el esqueleto de un algoritmo en una superclase delegando pasos específicos a las subclases.

* **Interfaces:** Definir contratos polimórficos entre entidades de distinta jerarquía.

* **Polimorfismo vs. Estados (Patrón *State*):** Modelar cambios de estado sin recurrir a *flags* booleanos ni condicionales rígidos.

* **Excepciones de Dominio y Clases Internas Estáticas (`static class`):** Validar invariantes y agrupar excepciones o estructuras auxiliares dentro de su contexto.

* **Streams, `Optional` y Lambdas:** Consultas declarativas sobre colecciones (`filter`, `map`, `anyMatch`, `min`, `sum`).

* **Features modernos de Java (`record`, `sealed` y *Pattern Matching*):** Modelado de datos inmutables y `switch` por tipos en reportes operativos sin `instanceof` + casteos manuales.

## Etapa 1: Contenedores y Cargas (`final`, `static` y *Template Method*)

La terminal gestiona el movimiento de **contenedores** que llegan al Puerto de Buenos Aires. Todo contenedor posee un **código identificador** (ej. `"MSCU-1042"`), un **peso tara** (peso del contenedor vacío en toneladas) y un **peso de carga** (en toneladas).

* **Inmutabilidad (`final`):** Una vez fabricado o despachado un contenedor, su código, su peso tara y su peso de carga **no pueden modificarse** (`private final`).

* **Reglas globales (`static final`):** Por normativa portuaria (Prefectura / Puerto Buenos Aires), ningún contenedor puede superar las **30 toneladas** de peso total (`PESO_MAXIMO_PERMITIDO`), ni tener pesos negativos. Además, existe un **cargo fijo base** de `$10.000` (`TARIFA_BASE_DIARIA`) común a todos los contenedores.

### Algoritmo de Costo Diario (*Template Method*)

El cálculo del **costo de almacenamiento diario** sigue siempre la misma estructura general para cualquier contenedor:

$$\text{Costo Diario} = \text{Tarifa Base} + \text{Costo por Peso} + \text{Adicional Específico}$$

* El **costo por peso** es siempre `$1.500` por cada tonelada de peso total (`pesoTara + pesoCarga`).

* El **adicional específico** depende de cada subtipo de contenedor.

### 1.1: Contenedor Estándar (Dry Van)

Se utiliza para carga general seca (autopartes, textiles, granos embolsados).

* **Adicional específico:** `$0` (no tiene recargos adicionales).

* **Costo total resultante:** `10.000 + 1.500 * pesoTotal`.

### 1.2: Contenedor Refrigerado (Reefer)

Se utiliza para exportación de carne argentina, frutas del Alto Valle o productos farmacéuticos que requieren cadena de frío. Además de los datos básicos (también `final`), se conoce su **temperatura objetivo** (en grados Celsius, ej. `-18.0`) y su **consumo eléctrico** (en kW/hora).

* **Adicional específico:** `$400` por cada kW/hora de consumo. Además, si la temperatura objetivo es **inferior a `0°C`**, se suma un recargo fijo de `$5.000` por mantenimiento criogénico.

### Requerimientos de la Etapa 1

* Garantizar mediante modificadores `final` que los atributos de los contenedores sean inmutables.

* Definir las constantes de negocio como `public static final` (o `protected static final`) en la superclase `Contenedor`.

* Implementar `costoDiario()` en `Contenedor` como un **Template Method** (`public final double costoDiario()`) que invoque un método abstracto `adicionalEspecifico()`.

* Crear una excepción propia de dominio (por ejemplo, `ContenedorInvalidoException`) y un método de fábrica estático (`static`) opcional para crear contenedores estándar de carga vacía (tara `2.0` tn).

### Escenario de prueba sugerido (`ContenedoresTest` con `@Nested`)

* **Contenedor Estándar `"DRY-01"`:** tara `2` tn, carga `18` tn $\rightarrow$ peso total `20` tn, costo diario `$40.000`.

* **Contenedor Estándar sobrecargado:** tara `3` tn, carga `28` tn $\rightarrow$ lanza excepción.

* **Contenedor Reefer `"REF-01"` (frutas):** tara `3` tn, carga `17` tn, temperatura `4.0°C`, consumo `10` kW/h $\rightarrow$ peso total `20` tn, costo diario `$44.000` (`40.000 + 4.000`).

* **Contenedor Reefer `"REF-02"` (carne congelada):** tara `3` tn, carga `17` tn, temperatura `-18.0°C`, consumo `15` kW/h $\rightarrow$ peso total `20` tn, costo diario `$51.000` (`40.000 + 6.000 + 5.000`).

## Etapa 2: Unidades de Transporte y Validaciones (Interfaces, *Template Method* y Clases Estáticas)

Para sacar los contenedores del puerto hacia los centros de distribución (ej. Zárate, Rosario o Mercado Central), la empresa utiliza distintas **unidades de transporte**.

Toda unidad de transporte implementa la interfaz `MedioDeTransporte`, que define las operaciones de **cargar contenedores**, calcular el **costo de traslado** a un destino y consultar disponibilidad.

### 2.1: Protocolo de Carga (*Template Method* en `UnidadTerrestre`)

Los camiones comparten la misma secuencia de validación al cargar un contenedor:

1. Verificar que la unidad esté habilitada para operar (en Etapa 3 dependerá de su estado).

2. Verificar que no supere la **cantidad máxima de contenedores**.

3. Verificar que no supere la **capacidad máxima de peso** (en toneladas).

4. Verificar **compatibilidad de carga** (si acepta o no contenedores refrigerados).

5. Agregar el contenedor a la carga.

Cada subclase define sus propios límites y si admite refrigeración, pero el algoritmo de validación y carga reside en una superclase abstracta (`UnidadTerrestre`).

### 2.2: Camión con Semirremolque (Chasis y Acoplado)

* Capacidad: **hasta 2 contenedores** y **45 toneladas** máximas.

* **No** admite contenedores refrigerados (lanza excepción si se intenta cargar uno).

* **Costo de traslado:** `$1.200` por kilómetro recorrido + `$50` por cada tonelada transportada por kilómetro (`distancia * (1200 + 50 * pesoTotalCargado)`).

### 2.3: Camión Bitren Refrigerado

* Capacidad: **hasta 3 contenedores** y **60 toneladas** máximas. Admite contenedores estándar y refrigerados.

* **Costo de traslado:** `$1.800` por kilómetro recorrido + `$40` por cada tonelada transportada por kilómetro. Si lleva al menos un contenedor refrigerado, suma un cargo fijo de `$15.000` por el uso del generador durante el viaje.

### 2.4: Barcaza Fluvial (Hidrovía Paraná-Paraguay)

* Implementa `MedioDeTransporte` directamente (no hereda de `UnidadTerrestre`).

* Capacidad: sin límite de cantidad de contenedores, pero hasta **500 toneladas** máximas. Acepta cualquier tipo de contenedor.

* **Costo de traslado:** tarifa base de `$80.000` + `$300` por kilómetro + `$20` por tonelada transportada (sin multiplicar por kilómetro).

### Requerimientos de la Etapa 2

* Utilizar **clases internas estáticas (`public static class`)** dentro de una clase `TransporteException` (o dentro de `MedioDeTransporte`) para agrupar las excepciones específicas del dominio sin proliferar decenas de archivos pequeños (ej. `TransporteException.CapacidadExcedidaException`, `TransporteException.CargaIncompatibleException`).

* Evitar el uso de `instanceof` para saber si un contenedor requiere frío: delegar en el mensaje polimórfico `contenedor.requiereRefrigeracion()`.

## Etapa 3: Mantenimiento y Desgaste de Unidades (Patrón *State*)

Las unidades terrestres sufren desgaste con los viajes realizados y pasan por distintos **estados operativos**:

1. **Operativo:** Es el estado inicial. Puede cargar contenedores y realizar viajes normalmente. Cada vez que realiza un viaje de más de `300 km`, suma un desgaste. Al acumular **3 viajes largos** (`> 300 km`), pasa automáticamente a estado **Requiere Revisión**.

2. **Requiere Revisión:** Puede seguir viajando, pero su capacidad máxima de carga se reduce al **70%** de su capacidad nominal (si actualmente tiene más peso que ese límite, no puede iniciar un viaje) y su costo de traslado tiene un recargo del **15%** por ineficiencia mecánica. Si realiza 2 viajes más en este estado, pasa a **Fuera de Servicio**.

3. **Fuera de Servicio:** La unidad no puede cargar contenedores ni realizar viajes (cualquier intento lanza una excepción).

Toda unidad puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo** y reinicia su contador de desgaste en cero.

> **Restricción:** No está permitido modelar los estados utilizando enumerados con `switch` de comportamiento ni variables booleanas. Debe resolverse mediante composición y delegación polimórfica (**Patrón State**).

## Etapa 4: Centro de Despacho, `record`, `Optional` y *Pattern Matching*

El **Centro de Despacho** administra la flota de unidades de transporte de la empresa y el historial de viajes realizados.

### Modelado de Viajes con `record`

Cada vez que una unidad realiza un traslado exitoso, se registra un comprobante inmutable utilizando un **`record`** de Java:

```java
public record HojaDeRuta(String destino, double distanciaKm, double pesoTransportado, double costoTotal) {
    // Compact constructor para validar precondiciones (distancia > 0, destino no vacío)
}
```

### Requerimientos del Centro de Despacho (Streams y `Optional`)

1. **Unidades disponibles para un contenedor:** Dada una lista de unidades en playa y un contenedor, obtener todas las unidades que actualmente están en condiciones de cargarlo.

2. **Mejor cotización (`Optional<MedioDeTransporte>`):** Dado un contenedor y una distancia en kilómetros, devolver un `Optional` con la unidad disponible que ofrezca el **menor costo de traslado**. Luego, proveer un método que devuelva la unidad elegida o lance una excepción de dominio usando `.orElseThrow(...)`.

3. **Peso total en tránsito:** Calcular el peso total de todos los contenedores actualmente cargados en toda la flota.

4. **¿Hay alerta de flota?:** Determinar si **más de la mitad** de las unidades terrestres de la flota se encuentran en estado `Requiere Revisión` o `Fuera de Servicio`.

5. **Total facturado en hojas de ruta:** Sumar el `costoTotal()` de todos los registros `HojaDeRuta` emitidos hacia un destino particular.

### Requerimientos de Aduana y Facturación (`sealed` + *Pattern Matching*)

Para emitir el **Manifiesto de Carga de Aduana (AFIP / DGA)**, `Contenedor` se define como una clase sellada (`public abstract sealed class Contenedor permits ContenedorEstandar, ContenedorReefer`). El exportador aduanero utiliza un `switch` con *Pattern Matching* (con deconstrucción o guardas `when`) para formatear cada línea del manifiesto:

* Si es `ContenedorEstandar`: `"ESTANDAR [<codigo>] - Peso: <pesoTotal> tn - Seguro carga seca"`

* Si es `ContenedorReefer` con temperatura menor a `0°C`: `"REEFER CONGELADO [<codigo>] - Temp: <temperatura>°C - Consumo: <consumo> kW/h - Precinto Senasa"`

* Si es `ContenedorReefer` con temperatura mayor o igual a `0°C`: `"REEFER REFRIGERADO [<codigo>] - Temp: <temperatura>°C - Consumo: <consumo> kW/h - Precinto Senasa"`

## Guía Sugerida para el Desarrollo en Clase (TDD)

1. **Iteración 1 (40 min):** Crear `ContenedoresTest` con `@Nested`. Implementar `Contenedor` con atributos `final`, constantes `static final`, método fábrica `static` y el *Template Method* `public final double costoDiario()`.

2. **Iteración 2 (45 min):** Crear `TransporteTest` con `@Nested` por tipo de transporte. Introducir `MedioDeTransporte`, el *Template Method* de carga en `UnidadTerrestre` y las excepciones agrupadas como `static class`.

3. **Iteración 3 (45 min):** Agregar `@Nested class EstadosOperativosTest`. Refactorizar `UnidadTerrestre` para delegar su comportamiento operativo a `EstadoOperativo` (Patrón *State*).

4. **Iteración 4 (35 min):** Crear `CentroDeDespachoTest`. Implementar el `record HojaDeRuta` (con *compact constructor*), las consultas con `Stream` y `Optional`, y el manifiesto aduanero con `sealed` + `switch` *Pattern Matching* con guardas `when` (`Java 21+`).