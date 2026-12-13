package unq.exception;

public abstract class ContenedorException extends RuntimeException {
    public ContenedorException(String message) {
        super(message);
    }

    public static class PesoExcedidoException extends ContenedorException {
        public PesoExcedidoException(String message) {
            super(message);
        }
    }

    public static class PesoInvalidoException extends ContenedorException {
        public PesoInvalidoException(String message) {
            super(message);
        }
    }
}
