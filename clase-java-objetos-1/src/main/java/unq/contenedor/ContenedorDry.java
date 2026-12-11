package unq.contenedor;

public class ContenedorDry extends Contenedor{
    public ContenedorDry(String codigo, double pesoTara, double pesoCarga) {
        super(codigo, pesoTara, pesoCarga);
    }

    @Override
    public double adicionalEspecifico() {
        return 0;
    }

}
