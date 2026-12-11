package unq.contenedor;

public final class ContenedorFactory {

    private static final double TARA_ESTANDAR = 2.0;
    private static final double TEMPERATURA_CONGELADO = -18.0;

    private ContenedorFactory() {}

    public static ContenedorDry crearEstandar(String codigo, double tara, double carga) {
        return new ContenedorDry(codigo, tara, carga);
    }

    public static ContenedorDry crearEstandarVacio(String codigo) {
        return new ContenedorDry(codigo, TARA_ESTANDAR, 0);
    }

    public static ContenedorReefeer crearRefrigerado(String codigo, double tara, double carga,
                                              double temperaturaObjetivo, double consumoElectrico) {
        return new ContenedorReefeer(codigo, tara, carga, temperaturaObjetivo, consumoElectrico);
    }

    public static ContenedorReefeer crearRefrigeradoCongelado(String codigo, double tara,
                                                       double carga, double consumoElectrico) {
        return new ContenedorReefeer(codigo, tara, carga, TEMPERATURA_CONGELADO, consumoElectrico);
    }
}