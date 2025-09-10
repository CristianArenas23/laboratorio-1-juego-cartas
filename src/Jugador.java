import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.Random;

public class Jugador {
    private final int TOTAL_CARTAS = 10;
    private final int SEPARACION = 40;
    private final int MARGEN = 10;
    private Carta[] cartas;
    private Random r;
    private String nombre;

    public Jugador(String nombreJugador) {
        nombre = nombreJugador;
        cartas = new Carta[TOTAL_CARTAS];
        r = new Random();
    }

    public void repartir() {
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN;
        JLabel[] lblCartas = new JLabel[TOTAL_CARTAS];
        int z = 0;

        for (Carta carta : cartas) {
            lblCartas[z] = carta.mostrar(pnl, posicion, MARGEN);
            posicion += SEPARACION;
            z++;
        }

        z = lblCartas.length - 1;
        for (JLabel lbl : lblCartas) {
            pnl.setComponentZOrder(lbl, z);
            z--;
        }

        pnl.revalidate();
        pnl.repaint();
    }

    public String getGrupos() {
        String resultado = "No se encontraron grupos";
        int[] contadores = new int[NombreCarta.values().length];

        for (Carta carta : cartas) {
            contadores[carta.getNombre().ordinal()]++;
        }

        boolean hayGrupos = false;
        for (int contador : contadores) {
            if (contador >= 2) {
                hayGrupos = true;
                break;
            }
        }

        if (hayGrupos) {
            resultado = "Se hallaron los siguientes grupos:\n";
            for (int p = 0; p < contadores.length; p++) {
                int contador = contadores[p];
                if (contador >= 2) {
                    resultado += Grupo.values()[contador] + " de " + NombreCarta.values()[p] + "\n";
                }
            }
        }
        return resultado;
    }

    public String getEscaleras() {
        String resultado = "No se encontraron escaleras";
        boolean encontrada = false;

        for (Pinta pinta : Pinta.values()) {
            int[] presentes = new int[NombreCarta.values().length];

            for (Carta carta : cartas) {
                if (carta.getPinta() == pinta) {
                    presentes[carta.getNombre().ordinal()] = 1;
                }
            }

            int consecutivas = 0;
            int inicio = -1;
            for (int i = 0; i < presentes.length; i++) {
                if (presentes[i] == 1) {
                    consecutivas++;
                    if (inicio == -1) inicio = i;
                    if (consecutivas >= 3) {
                        resultado = "Escalera de " + pinta + " desde " +
                            NombreCarta.values()[inicio] + " hasta " +
                            NombreCarta.values()[i] + "\n";
                        encontrada = true;
                    }
                } else {
                    consecutivas = 0;
                    inicio = -1;
                }
            }
        }
        return encontrada ? resultado : "No se encontraron escaleras";
    }

    public int calcularPuntaje() {
        boolean[] usadas = new boolean[TOTAL_CARTAS];

        int[] contadores = new int[NombreCarta.values().length];
        for (Carta carta : cartas) {
            contadores[carta.getNombre().ordinal()]++;
        }

        for (int i = 0; i < TOTAL_CARTAS; i++) {
            if (contadores[cartas[i].getNombre().ordinal()] >= 2) {
                usadas[i] = true;
            }
        }

        for (Pinta pinta : Pinta.values()) {
            int[] indices = new int[TOTAL_CARTAS];
            int count = 0;

            for (int i = 0; i < TOTAL_CARTAS; i++) {
                if (cartas[i].getPinta() == pinta) {
                    indices[count++] = i;
                }
            }

            for (int i = 0; i < count - 1; i++) {
                for (int j = i + 1; j < count; j++) {
                    if (cartas[indices[i]].getNombre().ordinal() > cartas[indices[j]].getNombre().ordinal()) {
                        int temp = indices[i];
                        indices[i] = indices[j];
                        indices[j] = temp;
                    }
                }
            }

            int consecutivas = 1;
            int inicio = 0;
            for (int i = 1; i < count; i++) {
                if (cartas[indices[i]].getNombre().ordinal() ==
                    cartas[indices[i - 1]].getNombre().ordinal() + 1) {
                    consecutivas++;
                    if (consecutivas >= 3) {
                        for (int k = inicio; k <= i; k++) {
                            usadas[indices[k]] = true;
                        }
                    }
                } else {
                    consecutivas = 1;
                    inicio = i;
                }
            }
        }

        int puntaje = 0;
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            if (!usadas[i]) {
                puntaje += cartas[i].getValor();
            }
        }
        return puntaje;
    }

    public String getSobrantes() {
        boolean[] usadas = new boolean[TOTAL_CARTAS];
        String resultado = "";

        int[] contadores = new int[NombreCarta.values().length];
        for (Carta carta : cartas) {
            contadores[carta.getNombre().ordinal()]++;
        }

        for (int i = 0; i < TOTAL_CARTAS; i++) {
            if (contadores[cartas[i].getNombre().ordinal()] >= 2) {
                usadas[i] = true;
            }
        }

        for (int i = 0; i < TOTAL_CARTAS; i++) {
            if (!usadas[i]) {
                resultado += cartas[i].getNombre() + " de " + cartas[i].getPinta() + "\n";
            }
        }

        return resultado.isEmpty() ? "No hay cartas sobrantes" : "Cartas sobrantes:\n" + resultado;
    }

    public String getNombre() {
        return nombre;
    }
}
