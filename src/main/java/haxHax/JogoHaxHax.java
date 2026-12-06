package haxHax;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class JogoHaxHax extends JPanel {
    public static final int LARGURA = 960;
    public static final int ALTURA = 540;

    private Estado estado = Estado.MENU;
    private String[] opcoes = {"Jogar", "Sair"};
    private int opcao = 0;
    private Timer timer;

    private String[] opcoesModo = {"Jogar campanha", "Loja"};
    private int opcaoModo = 0;
    private int moedas = 0;
    private BufferedImage imagemMoeda;

    public JogoHaxHax() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setFocusable(true);

        try {
            imagemMoeda = ImageIO.read(getClass().getResource("/imagens/moeda.png"));
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Nao achei a moeda");
        }

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                teclaPressionada(e.getKeyCode());
            }
        });

        // FPS -> 16ms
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
            // 'Partida' entra aqui depois, com os jogadores, etc.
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
        } else if (estado == Estado.MODOS) {
            desenharModos(g2);
        } else if (estado == Estado.LOJA) {
            desenharLoja(g2);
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
        textoCentral(g, "HAXHAX", new Font("Monospaced", Font.BOLD, 30), -120);

        Font fonte = new Font("Monospaced", Font.BOLD, 32);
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

    private void desenharModos(Graphics2D g) {
        g.setColor(new Color(20, 90, 40));
        g.fillRect(0, 0, LARGURA, ALTURA);

        Font fonte = new Font("Monospaced", Font.BOLD, 32);
        for (int i = 0; i < opcoesModo.length; i++) {
            if (i == opcaoModo) {
                g.setColor(Color.YELLOW);
                textoCentral(g, "> " + opcoesModo[i], fonte, i * 60 - 30);
            } else {
                g.setColor(Color.WHITE);
                textoCentral(g, opcoesModo[i], fonte, i * 60 - 30);
            }
        }

        g.setColor(Color.WHITE);
        textoCentral(g, "'ESC' -> Voltar", new Font("Monospaced", Font.BOLD, 20), 200);
    }

    private void desenharLoja(Graphics2D g) {
        g.setColor(new Color(20, 90, 40));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        textoCentral(g, "LOJA", new Font("Monospaced", Font.BOLD, 40), -200);

        if (imagemMoeda != null) {
            g.drawImage(imagemMoeda, LARGURA -150, 15, 40, 40, null);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 28));
        g.setColor(Color.YELLOW);
        g.drawString("x " + moedas, LARGURA - 100, 45);

        g.setColor(Color.WHITE);
        textoCentral(g, "'ESC' -> Voltar", new Font("Monospaced", Font.BOLD, 20), 200);
    }

    private void desenharPartida(Graphics2D g) {
        g.setColor(new Color(30, 130, 60));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        g.drawString("Partida ('ESC' -> Pausar)", 20, 20);
    }

    private void desenharPausa(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, LARGURA, ALTURA);

        g.setColor(Color.WHITE);
        textoCentral(g, "PAUSADO", new Font("Monospaced", Font.BOLD, 40), 0);
        textoCentral(g, "'ESC' -> Continuar | 'M' -> Ir para Menu", new Font("Monospaced", Font.PLAIN, 20), 50);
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
                    estado = Estado.MODOS;
                } else {
                    System.exit(0);
                }
            }
        }else if (estado == Estado.MODOS) {        // Adicionado
            if (tecla == KeyEvent.VK_UP) {
                opcaoModo--;
                if (opcaoModo < 0) {
                    opcaoModo = opcoesModo.length - 1;
                }
            } else if (tecla == KeyEvent.VK_DOWN) {
                opcaoModo++;
                if (opcaoModo >= opcoesModo.length) {
                    opcaoModo = 0;
                }
            } else if (tecla == KeyEvent.VK_ENTER) {
                if (opcaoModo == 0) {
                    estado = Estado.JOGANDO;
                } else {
                    estado = Estado.LOJA;
                }
            } else if (tecla == KeyEvent.VK_ESCAPE) {
                estado = Estado.MENU;
            }

        } else if (estado == Estado.LOJA) {         // Adicionado
            if (tecla == KeyEvent.VK_ESCAPE) {
                estado = Estado.MODOS;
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