package unq.exception;

public abstract class TransporteException extends RuntimeException {
    public TransporteException(String message) {
        super(message);
    }

    public static class CapacidadException extends ContenedorException{

        public CapacidadException(String message) {
            super(message);
        }
    }

    public static class PesoException extends ContenedorException{

        public PesoException(String message) {
            super(message);
        }
    }

    public static class RefrigeradoException extends ContenedorException{

        public RefrigeradoException(String message) {
            super(message);
        }
    }

    public static class CargaNoEncontradaException extends ContenedorException{

        public CargaNoEncontradaException(String message) {
            super(message);
        }
    }

}

