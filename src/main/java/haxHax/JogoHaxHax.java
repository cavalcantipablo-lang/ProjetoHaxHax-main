package haxHax;

import haxHax.estado.EstadoJogo;
import haxHax.estado.EstadoMenu;
import haxHax.loja.Skin;
import haxHax.util.RecursosVisuais;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// Gerencia o game loop e 'delega o fluxo de execução para o estado atual do jogo' (padrão State)
// Game loop -> ciclo que mantém o jogo rodando. A cada tick ele lê as ações do jogador, atualizada o estado do jogo e
// redesenha a tela
public class JogoHaxHax extends JPanel {
    public static final int LARGURA = 960;
    public static final int ALTURA = 540;
    private static final int INTERVALO_FRAME_MS = 16;

    private EstadoJogo estadoAtual;
    private final Timer timer;
    private int moedas;
    private final java.util.List<Skin> skins = new java.util.ArrayList<>();
    private int skinEquipada = -1;
    private boolean finalDesbloqueada;

    public JogoHaxHax() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setFocusable(true);

        this.moedas = 0;
        this.finalDesbloqueada = false;
        skins.add(new Skin("Flamengo", 0,
                RecursosVisuais.carregarImagem("/imagens/bola_flamengo.png")));
        skins.add(new Skin("Palmeiras", 0,
                RecursosVisuais.carregarImagem("/imagens/bola_palmeiras.png")));
        skins.add(new Skin("Fluminense", 0,
                RecursosVisuais.carregarImagem("/imagens/bola_fluminense.png")));
        skins.add(new Skin("Santos", 0,
                RecursosVisuais.carregarImagem("/imagens/bola_santos.png")));
        skins.add(new Skin("Corinthians", 0,
                RecursosVisuais.carregarImagem("/imagens/bola_corinthians.png")));
        this.estadoAtual = new EstadoMenu(this);

        configurarControles();

        this.timer = new Timer(INTERVALO_FRAME_MS, e -> {
            atualizar();
            repaint();
        });
    }

    // Registra os 'ouvintes de teclado' e diz ao estado ativo dos eventos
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

    // Inicia loops de atualização e renderização
    public void iniciar() {
        timer.start();
    }

    // Altera o estado ativo do jogo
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

    public int getMoedas() {
        return moedas;
    }

    public void adicionarMoedas(int quantidade) {
        if (quantidade > 0) {
            this.moedas += quantidade;
        }
    }

    public java.util.List<Skin> getSkins() { return skins; }

    public int getSkinEquipada() { return skinEquipada; }

    public void equiparSkin(int i) {
        if (skins.get(i).isComprada()) skinEquipada = i;
    }

    public void desequiparSkin() {
        skinEquipada = -1;
    }

    public boolean comprarSkin(int i) {
        Skin s = skins.get(i);
        if (s.isComprada() || moedas < s.getPreco()) return false;
        moedas -= s.getPreco();
        s.marcarComoComprada();
        return true;
    }

    public boolean isFinalDesbloqueada() {
        return finalDesbloqueada;
    }

    public void desbloquearFinal() {
        finalDesbloqueada = true;
    }
}