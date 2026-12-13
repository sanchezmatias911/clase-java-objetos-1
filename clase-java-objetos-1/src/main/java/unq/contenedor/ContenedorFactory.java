package unq.contenedor;

public final class ContenedorFactory {

    private static final double TARA_ESTANDAR = 2.0;
    private static final double TEMPERATURA_CONGELADO = -18.0;

    // Constructor privado para evitar que la instancien
    private ContenedorFactory() {}

    public static Contenedor crearEstandar(String codigo, double tara, double carga) {
        return new ContenedorDry(codigo, tara, carga);
    }

    public static Contenedor crearEstandarVacio(String codigo) {
        return new ContenedorDry(codigo, TARA_ESTANDAR, 0);
    }

    public static Contenedor crearRefrigerado(String codigo, double tara, double carga,
                                              double temperaturaObjetivo, double consumoElectrico) {
        return new ContenedorReefer(codigo, tara, carga, temperaturaObjetivo, consumoElectrico);
    }

    public static Contenedor crearRefrigeradoCongelado(String codigo, double tara,
                                                       double carga, double consumoElectrico) {
        return new ContenedorReefer(codigo, tara, carga, TEMPERATURA_CONGELADO, consumoElectrico);
    }
}