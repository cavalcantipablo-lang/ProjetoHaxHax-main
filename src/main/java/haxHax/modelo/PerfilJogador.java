package haxHax.modelo;

import haxHax.loja.Poder;
import haxHax.loja.Skin;
import haxHax.util.RecursosVisuais;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// Encapsula o progresso, o saldo de moedas, os poderes e o inventário de skins do jogador
public class PerfilJogador {
    public static final int NENHUMA_SKIN_EQUIPADA = -1;

    private int moedas;
    private final List<Skin> skins;
    private int skinEquipada;
    private boolean finalDesbloqueada;
    private final Set<Poder> poderesComprados;
    private Poder poderEquipado;

    public PerfilJogador() {
        this.moedas = 0;
        this.skins = new ArrayList<>();
        this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
        this.finalDesbloqueada = false;
        this.poderesComprados = EnumSet.noneOf(Poder.class);
        this.poderEquipado = null;

        inicializarCatalogoSkins();
    }

    private void inicializarCatalogoSkins() {
        skins.add(new Skin("Flamengo", 5,
                RecursosVisuais.carregarImagem("/imagens/farda_flamengo.png")));
        skins.add(new Skin("Palmeiras", 5,
                RecursosVisuais.carregarImagem("/imagens/farda_palmeiras.png")));
        skins.add(new Skin("Fluminense", 10,
                RecursosVisuais.carregarImagem("/imagens/farda_fluminense.png")));
        skins.add(new Skin("Santos", 15,
                RecursosVisuais.carregarImagem("/imagens/farda_santos.png")));
        skins.add(new Skin("Corinthians", 20,
                RecursosVisuais.carregarImagem("/imagens/farda_corinthians.png")));
    }

    public int getMoedas() {
        return moedas;
    }

    public void adicionarMoedas(int quantidade) {
        if (quantidade <= 0) {
            return;
        }
        this.moedas += quantidade;
    }

    public boolean gastarMoedas(int valor) {
        if (valor <= 0 || this.moedas < valor) {
            return false;
        }
        this.moedas -= valor;
        return true;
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
        if (skin.isComprada() || !gastarMoedas(skin.getPreco())) {
            return false;
        }

        skin.marcarComoComprada();
        return true;
    }

    public boolean possuiPoder(Poder poder) {
        return poder != null && poderesComprados.contains(poder);
    }

    public boolean comprarPoder(Poder poder) {
        if (poder == null || possuiPoder(poder) || !gastarMoedas(poder.getPreco())) {
            return false;
        }

        poderesComprados.add(poder);
        return true;
    }

    public Poder getPoderEquipado() {
        return poderEquipado;
    }

    public boolean equiparPoder(Poder poder) {
        if (!possuiPoder(poder)) {
            return false;
        }

        this.poderEquipado = poder;
        return true;
    }

    public void desequiparPoder() {
        this.poderEquipado = null;
    }

    public boolean isFinalDesbloqueada() {
        return finalDesbloqueada;
    }

    public void desbloquearFinal() {
        this.finalDesbloqueada = true;
    }
}