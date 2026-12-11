package haxHax.modelo;

import haxHax.loja.Skin;
import haxHax.util.RecursosVisuais;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Para encapsular o progresso, o saldo de moedas e o inventário de skinks do jogador
public class PerfilJogador {
    public static final int NENHUMA_SKIN_EQUIPADA = -1;

    private int moedas;
    private final List<Skin> skins;
    private int skinEquipada;
    private boolean finalDesbloqueada;

    public PerfilJogador() {
        this.moedas = 0;
        this.skins = new ArrayList<>();
        this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
        this.finalDesbloqueada = false;

        inicializarCatalogoSkins();
    }

    private void inicializarCatalogoSkins() {
        skins.add(new Skin("Flamengo", 0,
                RecursosVisuais.carregarImagem("/imagens/farda_flamengo.png")));
        skins.add(new Skin("Palmeiras", 0,
                RecursosVisuais.carregarImagem("/imagens/farda_palmeiras.png")));
        skins.add(new Skin("Fluminense", 0,
                RecursosVisuais.carregarImagem("/imagens/farda_fluminense.png")));
        skins.add(new Skin("Santos", 0,
                RecursosVisuais.carregarImagem("/imagens/farda_santos.png")));
        skins.add(new Skin("Corinthians", 0,
                RecursosVisuais.carregarImagem("/imagens/farda_corinthians.png")));
    }

    public int getMoedas() {
        return moedas;
    }

    public void adicionarMoedas(int quantidade) {
        if (quantidade > 0) {
            this.moedas += quantidade;
        }
    }

    public List<Skin> getSkins() {
        return Collections.unmodifiableList(skins);
    }

    public int getSkinEquipada() {
        return skinEquipada;
    }

    public boolean isIndiceSkinValido(int indiceSkin) {
        return indiceSkin >= 0 && indiceSkin < skins.size();
    }

    public void equiparSkin(int indiceSkin) {
        if (!isIndiceSkinValido(indiceSkin)) {
            return;
        }

        if (skins.get(indiceSkin).isComprada()) {
            this.skinEquipada = indiceSkin;
        }
    }

    public void desequiparSkin() {
        this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
    }

    public boolean comprarSkin(int indiceSkin) {
        if (!isIndiceSkinValido(indiceSkin)) {
            return false;
        }

        Skin skin = skins.get(indiceSkin);
        if (skin.isComprada() || moedas < skin.getPreco()) {
            return false;
        }

        moedas -= skin.getPreco();
        skin.marcarComoComprada();
        return true;
    }

    public boolean isFinalDesbloqueada() {
        return finalDesbloqueada;
    }

    public void desbloquearFinal() {
        this.finalDesbloqueada = true;
    }
}