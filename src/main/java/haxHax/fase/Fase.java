package haxHax.fase;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;

// Representa a estrutura base e as regras espaciais de uma partida
public abstract class Fase {
    protected static final int RAIO_CIRCULO_CENTRAL = 70;
    protected static final int RAIO_PONTO_CENTRAL = 4;
    protected static final int PROFUNDIDADE_GOL = 25;
    protected static final int RAIO_TRAVE = 6;
    protected static final float ESPESSURA_LINHA_CAMPO = 3.0f;
    protected static final Color COR_REDE_GOL = new Color(0, 0, 0, 80);

    private final String numero;
    private final String nome;
    private final int campoX;
    private final int campoY;
    private final int campoLargura;
    private final int campoAltura;
    private final int golAltura;
    private final Color corCampo;

    public Fase(String numero, String nome, int campoX, int campoY,
                int campoLargura, int campoAltura, int golAltura, Color corCampo) {
        this.numero = numero;
        this.nome = nome;
        this.campoX = campoX;
        this.campoY = campoY;
        this.campoLargura = campoLargura;
        this.campoAltura = campoAltura;
        this.golAltura = golAltura;
        this.corCampo = corCampo;

        configurarCenario();
    }

    // Inicializa os elementos específicos de cada fase
    protected abstract void configurarCenario();

    // Atualiza a lógica das entidades e colisões da fase a cada frame
    public void atualizar() {
        // Espaço reservado para atualização de jogador, bola, inimigo, itens e colisões
    }

    // Renderiza o gramado, as marcações, os gols e os elementos em campo
    public void desenhar(Graphics2D g) {
        Stroke tracoOriginal = g.getStroke();

        desenharGramadoEMarcacoes(g);
        desenharGolsETraves(g);

        g.setStroke(tracoOriginal);
    }

    private void desenharGramadoEMarcacoes(Graphics2D g) {
        g.setColor(corCampo);
        g.fillRect(campoX, campoY, campoLargura, campoAltura);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(ESPESSURA_LINHA_CAMPO));
        g.drawRect(campoX, campoY, campoLargura, campoAltura);

        int meioX = campoX + campoLargura / 2;
        int meioY = campoY + campoAltura / 2;
        int diametroCentral = RAIO_CIRCULO_CENTRAL * 2;
        int diametroPonto = RAIO_PONTO_CENTRAL * 2;

        g.drawLine(meioX, campoY, meioX, campoY + campoAltura);
        g.drawOval(meioX - RAIO_CIRCULO_CENTRAL, meioY - RAIO_CIRCULO_CENTRAL, diametroCentral, diametroCentral);
        g.fillOval(meioX - RAIO_PONTO_CENTRAL, meioY - RAIO_PONTO_CENTRAL, diametroPonto, diametroPonto);
    }

    private void desenharGolsETraves(Graphics2D g) {
        int golY = getGolY();
        int xGolEsquerdo = campoX - PROFUNDIDADE_GOL;
        int xGolDireito = campoX + campoLargura;

        g.setColor(COR_REDE_GOL);
        g.fillRect(xGolEsquerdo, golY, PROFUNDIDADE_GOL, golAltura);
        g.fillRect(xGolDireito, golY, PROFUNDIDADE_GOL, golAltura);

        g.setColor(Color.WHITE);
        g.drawRect(xGolEsquerdo, golY, PROFUNDIDADE_GOL, golAltura);
        g.drawRect(xGolDireito, golY, PROFUNDIDADE_GOL, golAltura);

        desenharTrave(g, campoX, golY);
        desenharTrave(g, campoX, golY + golAltura);
        desenharTrave(g, xGolDireito, golY);
        desenharTrave(g, xGolDireito, golY + golAltura);
    }

    private void desenharTrave(Graphics2D g, int centroX, int centroY) {
        int diametroTrave = RAIO_TRAVE * 2;
        g.fillOval(centroX - RAIO_TRAVE, centroY - RAIO_TRAVE, diametroTrave, diametroTrave);
    }

    public int getGolY() {
        return campoY + (campoAltura - golAltura) / 2;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public int getCampoX() {
        return campoX;
    }

    public int getCampoY() {
        return campoY;
    }

    public int getCampoLargura() {
        return campoLargura;
    }

    public int getCampoAltura() {
        return campoAltura;
    }

    public int getGolAltura() {
        return golAltura;
    }

    public int getProfundidadeGol() {
        return PROFUNDIDADE_GOL;
    }

    public int getRaioTrave() {
        return RAIO_TRAVE;
    }

    public double getAceleracaoAdversario() {
        return 0.07;
    }

    public double getVelocidadeMaximaAdversario() {
        return 2.2;
    }
}