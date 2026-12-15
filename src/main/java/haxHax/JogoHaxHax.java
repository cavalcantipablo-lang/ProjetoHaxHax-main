package haxHax;

import haxHax.estado.EstadoJogo;
import haxHax.estado.EstadoMenu;
import haxHax.modelo.PerfilJogador;
import haxHax.persistencia.PersistenciaPerfil;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// gerencia o game loop e delega o fluxo de execucao para o estado atual de jogo (como se comporta o padrao State)
// Para gerenciar o game loop e delegar o fluxo de execução para o estado atual do jogo (padrão State)
public class JogoHaxHax extends JPanel {
    public static final int LARGURA = 960;
    public static final int ALTURA = 540;
    private static final int INTERVALO_FRAME_MS = 16;

    private final Timer timer;
    private final PerfilJogador perfilJogador;
    private EstadoJogo estadoAtual;

    public JogoHaxHax() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setFocusable(true);

        this.estadoAtual = new EstadoMenu(this);
        this.perfilJogador = new PerfilJogador();

        PersistenciaPerfil persistencia = new PersistenciaPerfil();
        persistencia.carregar(this.perfilJogador);
        this.perfilJogador.vincularPersistencia(persistencia);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            persistencia.salvar(this.perfilJogador);
        }));

        configurarControles();

        this.timer = new Timer(INTERVALO_FRAME_MS, e -> {
            atualizar();
            repaint();
        });
    }

    private void configurarControles() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                estadoAtual.teclaPressionada(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                estadoAtual.teclaSolta(e.getKeyCode());
            }
        });
    }

    public void iniciar() {
        timer.start();
    }

    public void trocarEstado(EstadoJogo novoEstado) {
        if (novoEstado != null) {
            this.estadoAtual = novoEstado;
        }
    }

    private void atualizar() {
        estadoAtual.atualizar();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        estadoAtual.desenhar(g2);
    }

    public PerfilJogador getPerfilJogador() {
        return perfilJogador;
    }
}