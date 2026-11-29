package br.ufrn.imd.reuso;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/* Classe abstrata usada no historico: cada operacao valida e executa suas proprias regras. */
public abstract class Operacao implements Identificavel {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final LocalDateTime dataHora;
    private boolean registrada;

    protected Operacao(int id) {
        this(id, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    protected Operacao(int id, LocalDateTime dataHora) {
        this.id = id;
        this.dataHora = dataHora;
    }

    void restaurarRegistrada() { registrada = true; }

    // Polimorfismo 2: Recuperacao, Descarte e Doacao implementam validar/efetivar de formas diferentes.
    public final void executar() throws NegocioException {
        if (registrada) throw new OperacaoNaoPermitidaException("A operacao ja foi registrada.");
        validar();
        efetivar();
        registrada = true;
    }

    protected abstract void validar() throws NegocioException;
    protected abstract void efetivar() throws NegocioException;
    public abstract Usuario getResponsavel();
    public abstract boolean envolve(Equipamento equipamento);
    public abstract String getTipoOperacao();
    public abstract String getResumo();

    protected boolean isRegistrada() { return registrada; }
    @Override public int getId() { return id; }
    public LocalDateTime getDataHora() { return dataHora; }
}
