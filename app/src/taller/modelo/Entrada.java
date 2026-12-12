package taller.modelo;

import java.util.List;

/** Una entrada del diario: una acción del usuario (uno o varios comandos atómicos). */
public record Entrada(long instante, int dia, String descripcion, String categoria, List<Comando> comandos) {
}
