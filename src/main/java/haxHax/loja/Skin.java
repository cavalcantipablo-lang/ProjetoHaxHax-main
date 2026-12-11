package haxHax.loja;

import java.awt.image.BufferedImage;

// Representa uma skin disponível
public class Skin {
    private final String nome;
    private final int preco;
    private final BufferedImage imagem;
    private boolean comprada;

    public Skin(String nome, int preco, BufferedImage imagem) {
        this.nome = nome;
        this.preco = preco;
        this.imagem = imagem;
        this.comprada = false;
    }

    public String getNome() {
        return nome;
    }

    public int getPreco() {
        return preco;
    }

    public BufferedImage getImagem() {
        return imagem;
    }

    public boolean isComprada() {
        return comprada;
    }

    public void marcarComoComprada() {
        this.comprada = true;
    }
}