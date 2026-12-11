package unq.contenedor;

public class ContenedorReefeer extends Contenedor{

    private double temperaturaObjetivo;
    private double consumoELectrico;
    private final double PRECIO_KW_HORA=400;
    private final double RECARGO_CRIOGENICO=5000;

    public ContenedorReefeer(String codigo, double pesoTara, double pesoCarga, double temperaturaObjetivo, double consumoELectrico) {
        super(codigo, pesoTara, pesoCarga);
        this.consumoELectrico=consumoELectrico;
        this.temperaturaObjetivo=temperaturaObjetivo;
    }

    @Override
    public double adicionalEspecifico() {
        return PRECIO_KW_HORA * consumoELectrico + this.costoPorTemperatura();
    }

    private double costoPorTemperatura() {
        if (temperaturaObjetivo<0) { return RECARGO_CRIOGENICO; } else { return 0; }
        // return temperaturaObjetivo < 0 ? RECARGO_CRIOGENICO : 0;
    }
}
