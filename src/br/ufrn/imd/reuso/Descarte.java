package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Descarte gerado quando a tentativa de recuperacao nao teve sucesso. */
public class Descarte extends Operacao {
    private static final long serialVersionUID = 1L;
    private final Recuperacao recuperacao;
    private final String motivo;
    private final List<PecaUtilizada> pecasUtilizadas;
    private final List<PecaReaproveitada> pecasReaproveitadas = new ArrayList<>();

    public Descarte(int id, Recuperacao recuperacao, String motivo,
                    List<PecaUtilizada> utilizadas, List<PecaReaproveitada> reaproveitadas)
            throws DadosInvalidosException {
        super(id);
        if (recuperacao == null) throw new DadosInvalidosException("A recuperacao e obrigatoria.");
        this.recuperacao = recuperacao;
        this.motivo = motivo == null ? "" : motivo.trim();
        this.pecasUtilizadas = new ArrayList<>(utilizadas);
        this.pecasReaproveitadas.addAll(reaproveitadas);
    }

    Descarte(int id, java.time.LocalDateTime dataHora, Recuperacao recuperacao, String motivo)
            throws DadosInvalidosException {
        super(id, dataHora);
        if (recuperacao == null) throw new DadosInvalidosException("A recuperacao e obrigatoria.");
        this.recuperacao = recuperacao;
        this.motivo = motivo == null ? "" : motivo.trim();
        this.pecasUtilizadas = new ArrayList<>(recuperacao.getPecasUtilizadas());
        recuperacao.vincularDescarte(this);
        restaurarRegistrada();
    }

    void restaurarPecaReaproveitada(PecaReaproveitada item) {
        item.vincular(this);
        pecasReaproveitadas.add(item);
        item.getPeca().registrarReaproveitamento(item);
    }

    @Override
    protected void validar() throws NegocioException {
        if (motivo.isBlank()) throw new DadosInvalidosException("O motivo do descarte e obrigatorio.");
        recuperacao.verificarPodeConcluir(EstadoRecuperacao.CONCLUIDA_SEM_SUCESSO);
        recuperacao.validarConsumo(pecasUtilizadas);
        for (PecaReaproveitada item : pecasReaproveitadas) {
            if (item.getQuantidade() <= 0) {
                throw new DadosInvalidosException("A quantidade reaproveitada deve ser positiva.");
            }
        }
    }

    @Override
    protected void efetivar() throws NegocioException {
        recuperacao.registrarConclusao(pecasUtilizadas, EstadoRecuperacao.CONCLUIDA_SEM_SUCESSO);
        recuperacao.vincularDescarte(this);
        recuperacao.getEquipamento().descartar();
        for (PecaReaproveitada item : pecasReaproveitadas) {
            item.getPeca().adicionar(item.getQuantidade());
            item.vincular(this);
            item.getPeca().registrarReaproveitamento(item);
        }
    }

    @Override public Usuario getResponsavel() { return recuperacao.getTecnico(); }
    @Override public boolean envolve(Equipamento equipamento) { return recuperacao.getEquipamento() == equipamento; }
    @Override public String getTipoOperacao() { return "Descarte"; }
    @Override public String getResumo() {
        int total = 0;
        for (PecaReaproveitada item : pecasReaproveitadas) total += item.getQuantidade();
        return "Equipamento #" + recuperacao.getEquipamento().getId() + " - motivo: " + motivo
                + " - " + total + " unidade(s) reaproveitada(s)";
    }

    public Recuperacao getRecuperacao() { return recuperacao; }
    public Equipamento getEquipamento() { return recuperacao.getEquipamento(); }
    public String getMotivo() { return motivo; }
    public List<PecaReaproveitada> getPecasReaproveitadas() {
        return Collections.unmodifiableList(pecasReaproveitadas);
    }
}
