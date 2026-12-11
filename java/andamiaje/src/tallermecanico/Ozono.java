package tallermecanico;

public class Ozono extends DecoradorLavado {

    private static final double PRECIO_OZONO = 15.0;

    public Ozono(ComponenteLavado lavadoEnvuelto) {
        super(lavadoEnvuelto);
    }

    @Override
    public double getCoste() {
        return super.getCoste() + PRECIO_OZONO;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Desinfección con ozono";
    }

}