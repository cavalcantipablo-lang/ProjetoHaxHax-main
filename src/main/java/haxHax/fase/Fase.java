package haxHax.fase;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Fase {

    private String numero;
    private String nome;
    private int campoX;
    private int campoY;
    private int campoLargura;
    private int campoAltura;
    private int golAltura;
    private Color corCampo;

    // aqui entra a bola ela comeca
    // aqui entram os jogadores posicao inicial de cada um deles
    // aqui entra o inimigo a ia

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
    }

    public void atualizar() {
        // aqui entra a atualizacao da bola, do personagem e do inimigo
        // aqui entra a colisao deles com as paredes e as trave
    }

    public void desenhar(Graphics2D g) {
        g.setColor(corCampo);
        g.fillRect(campoX, campoY, campoLargura, campoAltura);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawRect(campoX, campoY, campoLargura, campoAltura);

        int meioX = campoX + campoLargura / 2;
        int meioY = campoY + campoAltura / 2;
        g.drawLine(meioX, campoY, meioX, campoY + campoAltura);
        g.drawOval(meioX - 70, meioY - 70, 140, 140);
        g.fillOval(meioX - 4, meioY - 4, 8, 8);


        int golY = campoY + (campoAltura - golAltura) / 2;
        g.setColor(new Color(0, 0, 0, 80));
        g.fillRect(campoX - 25, golY, 25, golAltura);
        g.fillRect(campoX + campoLargura, golY, 25, golAltura);
        g.setColor(Color.WHITE);
        g.drawRect(campoX - 25, golY, 25, golAltura);
        g.drawRect(campoX + campoLargura, golY, 25, golAltura);


        g.fillOval(campoX - 6, golY - 6, 12, 12);
        g.fillOval(campoX - 6, golY + golAltura - 6, 12, 12);
        g.fillOval(campoX + campoLargura - 6, golY - 6, 12, 12);
        g.fillOval(campoX + campoLargura - 6, golY + golAltura - 6, 12, 12);
        g.setStroke(new BasicStroke(1));

        // aqui entram a bola, o personagem e o inimigo desenhado no campo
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
}