import soccerHeads.JogoSoccerHeads;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Soccer Heads");
            JogoSoccerHeads jogo = new JogoSoccerHeads();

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