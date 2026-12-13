package unq.transporte;

public class RequiereRevision implements EstadoTransporte{

    private static final double RECARGO_REVISION = 1.15;
    @Override
    public void viajar(CamionSemiRemolque camion, double kilometros) {
        camion.sumarKilometros(kilometros);
    }

    @Override
    public double costoTraslado(CamionSemiRemolque transporte, double kilometros) {
        return transporte.costoBaseTraslado(kilometros) * RECARGO_REVISION;
    }
}
