package tallermecanico;

public class Encerado extends DecoradorLavado {

    private static final double PRECIO_ENCERADO = 10.0;

    public Encerado(ComponenteLavado lavadoEnvuelto) {
        super(lavadoEnvuelto);
    }

    @Override
    public double getCoste() {
        return super.getCoste() + PRECIO_ENCERADO;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Encerado";
    }

}