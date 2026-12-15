package haxHax.modelo;

import haxHax.loja.Poder;
import haxHax.loja.Skin;
import haxHax.persistencia.PersistenciaPerfil;
import haxHax.util.RecursosVisuais;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// encapsula o progresso, o saldo de moedas, os poderes e o inventário de skins do jogador
public class PerfilJogador {
    public static final int NENHUMA_SKIN_EQUIPADA = -1;

    private int moedas;
    private final List<Skin> skins;
    private int skinEquipada;
    private boolean finalDesbloqueada;
    private final Set<Poder> poderesComprados;
    private Poder poderEquipado;
    private PersistenciaPerfil persistencia;

    public PerfilJogador() {
        this.moedas = 0;
        this.skins = new ArrayList<>();
        this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
        this.finalDesbloqueada = false;
        this.poderesComprados = EnumSet.noneOf(Poder.class);
        this.poderEquipado = null;

        inicializarCatalogoSkins();
    }

    public void vincularPersistencia(PersistenciaPerfil persistencia) {
        this.persistencia = persistencia;
    }

    private void salvarAlteracoes() {
        if (persistencia != null) {
            persistencia.salvar(this);
        }
    }

    public void restaurarDadosPersistidos(
            int moedas,
            boolean finalDesbloqueada,
            List<Integer> indicesSkinsCompradas,
            int indiceSkinEquipada,
            List<Poder> poderes,
            Poder poderEquipado) {

        this.moedas = Math.max(0, moedas);
        this.finalDesbloqueada = finalDesbloqueada;

        if (indicesSkinsCompradas != null) {
            for (int indice : indicesSkinsCompradas) {
                if (isIndiceSkinValido(indice)) {
                    skins.get(indice).marcarComoComprada();
                }
            }
        }

        if (isIndiceSkinValido(indiceSkinEquipada) && skins.get(indiceSkinEquipada).isComprada()) {
            this.skinEquipada = indiceSkinEquipada;
        } else {
            this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
        }

        this.poderesComprados.clear();
        if (poderes != null) {
            for (Poder poder : poderes) {
                if (poder != null) {
                    this.poderesComprados.add(poder);
                }
            }
        }

        if (poderEquipado != null && this.poderesComprados.contains(poderEquipado)) {
            this.poderEquipado = poderEquipado;
        } else {
            this.poderEquipado = null;
        }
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
        salvarAlteracoes();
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
            salvarAlteracoes();
        }
    }

    public void desequiparSkin() {
        this.skinEquipada = NENHUMA_SKIN_EQUIPADA;
        salvarAlteracoes();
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
        salvarAlteracoes();
        return true;
    }

    public boolean consumirPoderEquipado() {
        if (this.poderEquipado == null) {
            return false;
        }

        this.poderesComprados.remove(this.poderEquipado);
        this.poderEquipado = null;
        salvarAlteracoes();
        return true;
    }

    public Set<Poder> getPoderesComprados() {
        return Collections.unmodifiableSet(poderesComprados);
    }

    public boolean possuiPoder(Poder poder) {
        return poder != null && poderesComprados.contains(poder);
    }

    public boolean comprarPoder(Poder poder) {
        if (poder == null || possuiPoder(poder) || !gastarMoedas(poder.getPreco())) {
            return false;
        }

        poderesComprados.add(poder);
        salvarAlteracoes();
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
        salvarAlteracoes();
        return true;
    }

    public void desequiparPoder() {
        this.poderEquipado = null;
        salvarAlteracoes();
    }

    public boolean isFinalDesbloqueada() {
        return finalDesbloqueada;
    }

    public void desbloquearFinal() {
        this.finalDesbloqueada = true;
        salvarAlteracoes();
    }
}