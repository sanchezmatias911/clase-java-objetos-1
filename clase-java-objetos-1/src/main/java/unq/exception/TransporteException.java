package unq.exception;

public abstract class TransporteException extends RuntimeException {
    public TransporteException(String message) {
        super(message);
    }

  public static class RefrigeradoException extends TransporteException {
    public RefrigeradoException(String message) {
      super(message);
    }
  }
  public static class CargaNoEncontradaException extends TransporteException {
    public CargaNoEncontradaException(String message) {
      super(message);
    }
  }

  public static class PesoExcedidoException extends TransporteException {
    public PesoExcedidoException(String message) {
      super(message);
    }
  }

  public static class CapacidadException extends TransporteException {
    public CapacidadException(String message) {
      super(message);
    }
  }
  public static class DistanciaInvalidaException extends TransporteException {
    public DistanciaInvalidaException(String message) {
      super(message);
    }
  }


}



