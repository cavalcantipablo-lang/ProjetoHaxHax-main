package soccerHeads;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class JogoSoccerHeads extends JPanel {

    public static final int LARGURA = 960;
    public static final int ALTURA = 540;

    private Estado estado = Estado.MENU;
    private String[] opcoes = {"Jogar", "Sair"};
    private int opcao = 0;
    private Timer timer;

    public JogoSoccerHeads() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                teclaPressionada(e.getKeyCode());
            }
        });

        // Aqui e meio que os fps, com 16ms
        timer = new Timer(16, e -> {
            atualizar();
            repaint();
        });
    }

    public void iniciar() {
        timer.start();
    }

    private void atualizar() {
        if (estado == Estado.JOGANDO) {
            // A partida vai entrar aqui depois, com os jogadores e tals.
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (estado == Estado.MENU) {
            desenharMenu(g2);
        } else if (estado == Estado.JOGANDO) {
            desenharPartida(g2);
        } else if (estado == Estado.PAUSADO) {
            desenharPartida(g2);
            desenharPausa(g2);
        }
    }

    private void desenharMenu(Graphics2D g) {
        g.setColor(new Color(20, 90, 40));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        textoCentral(g, "SOCCER HEADS", new Font("Monospaced", Font.BOLD, 30), -120);

        Font fonte = new Font("Monospaced", Font.PLAIN, 28);
        for (int i = 0; i < opcoes.length; i++) {
            if (i == opcao) {
                g.setColor(Color.YELLOW);
                textoCentral(g, "> " + opcoes[i], fonte, i * 50);
            } else {
                g.setColor(Color.WHITE);
                textoCentral(g, opcoes[i], fonte, i * 50);
            }
        }
    }

    private void desenharPartida(Graphics2D g) {
        g.setColor(new Color(30, 130, 60));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        g.drawString("Partida (ESC pausa)", 20, 20);
    }

    private void desenharPausa(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        textoCentral(g, "PAUSADO", new Font("Monospaced", Font.BOLD, 40), 0);
        textoCentral(g, "ESC continua | M menu", new Font("Monospaced", Font.PLAIN, 20), 50);
    }

    private void textoCentral(Graphics2D g, String texto, Font fonte, int deslocY) {
        FontMetrics fm = g.getFontMetrics(fonte);
        int x = (LARGURA - fm.stringWidth(texto)) / 2;
        int y = (ALTURA - fm.getHeight()) / 2 + fm.getAscent();
        g.setFont(fonte);
        g.drawString(texto, x, y + deslocY);
    }

    private void teclaPressionada(int tecla) {
        if (estado == Estado.MENU) {
            if (tecla == KeyEvent.VK_UP) {
                opcao--;
                if (opcao < 0) {
                    opcao = opcoes.length - 1;
                }
            } else if (tecla == KeyEvent.VK_DOWN) {
                opcao++;
                if (opcao >= opcoes.length) {
                    opcao = 0;
                }
            } else if (tecla == KeyEvent.VK_ENTER) {
                if (opcao == 0) {
                    estado = Estado.JOGANDO;
                } else {
                    System.exit(0);
                }
            }
        } else if (estado == Estado.JOGANDO) {
            if (tecla == KeyEvent.VK_ESCAPE) {
                estado = Estado.PAUSADO;
            }
        } else if (estado == Estado.PAUSADO) {
            if (tecla == KeyEvent.VK_ESCAPE) {
                estado = Estado.JOGANDO;
            } else if (tecla == KeyEvent.VK_M) {
                estado = Estado.MENU;
            }
        }
    }
}