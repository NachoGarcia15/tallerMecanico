package tallermecanico;

public abstract class DecoradorLavado implements ComponenteLavado {

    protected final ComponenteLavado lavadoEnvuelto;

    protected DecoradorLavado(ComponenteLavado lavadoEnvuelto) {
        assert lavadoEnvuelto != null : "El componente de lavado a decorar no puede ser null";
        this.lavadoEnvuelto = lavadoEnvuelto;
        actualizarLavadoBase(lavadoEnvuelto, this);
    }

    private void actualizarLavadoBase(ComponenteLavado componente, ComponenteLavado decoradorExterior) {

        if (componente instanceof Lavado) {
            Lavado lavado = (Lavado) componente;
            lavado.setServicioDecorado(decoradorExterior);
            return;
        }

        if (componente instanceof DecoradorLavado) {
            DecoradorLavado decorador = (DecoradorLavado) componente;
            actualizarLavadoBase(decorador.lavadoEnvuelto, decoradorExterior);
        }
    }

    @Override
    public double getCoste() {
        return this.lavadoEnvuelto.getCoste();
    }

    @Override
    public String getDescripcion() {
        return this.lavadoEnvuelto.getDescripcion();
    }

}