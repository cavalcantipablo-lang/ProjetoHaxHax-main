package haxHax.controle;

import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

// Mapeamento do estado das teclas
public class ControleJogador {
    private final Set<Integer> teclasPressionadas = new HashSet<>();
    private final Set<Integer> teclasDeChute = new HashSet<>();

    private boolean chuteSolicitado;

    public void teclaPressionada(int codigoTecla) {
        teclasPressionadas.add(codigoTecla);

        if (ehTeclaDeChute(codigoTecla)) {
            if (teclasDeChute.isEmpty()) {
                chuteSolicitado = true;
            }
            teclasDeChute.add(codigoTecla);
        }
    }

    public void teclaSolta(int codigoTecla) {
        teclasPressionadas.remove(codigoTecla);
        teclasDeChute.remove(codigoTecla);
    }

    // Reseta o estado das teclas
    public void limparTeclas() {
        teclasPressionadas.clear();
        teclasDeChute.clear();
        chuteSolicitado = false;
    }

    public double getMovimentoX() {
        double movimento = 0;

        if (teclasPressionadas.contains(KeyEvent.VK_A)
                || teclasPressionadas.contains(KeyEvent.VK_LEFT)) {
            movimento--;
        }

        if (teclasPressionadas.contains(KeyEvent.VK_D)
                || teclasPressionadas.contains(KeyEvent.VK_RIGHT)) {
            movimento++;
        }

        return movimento;
    }

    public double getMovimentoY() {
        double movimento = 0;

        if (teclasPressionadas.contains(KeyEvent.VK_W)
                || teclasPressionadas.contains(KeyEvent.VK_UP)) {
            movimento--;
        }

        if (teclasPressionadas.contains(KeyEvent.VK_S)
                || teclasPressionadas.contains(KeyEvent.VK_DOWN)) {
            movimento++;
        }

        return movimento;
    }

    public boolean consumirChute() {
        boolean solicitado = chuteSolicitado;
        chuteSolicitado = false;
        return solicitado;
    }

    private boolean ehTeclaDeChute(int codigoTecla) {
        return codigoTecla == KeyEvent.VK_X
                || codigoTecla == KeyEvent.VK_SPACE
                || codigoTecla == KeyEvent.VK_CONTROL
                || codigoTecla == KeyEvent.VK_SHIFT
                || codigoTecla == KeyEvent.VK_NUMPAD0;
    }
}