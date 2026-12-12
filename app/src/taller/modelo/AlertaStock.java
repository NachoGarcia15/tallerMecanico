package taller.modelo;

/** Alerta generada cuando un repuesto queda bajo mínimos (patrón Observer). */
public record AlertaStock(int dia, String codigo, String nombre, int stock, int minimo, long instante) {
}
