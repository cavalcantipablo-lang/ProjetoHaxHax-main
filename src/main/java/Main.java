import haxHax.JogoHaxHax;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("HAXHAX");
            JogoHaxHax jogo = new JogoHaxHax();

            janela.add(jogo);
            janela.pack();
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);

            jogo.requestFocusInWindow();
            jogo.iniciar();
        });
    }
}