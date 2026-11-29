package br.ufrn.imd.reuso;

/* Registra uma entrada de estoque que veio de um equipamento descartado. */
public class PecaReaproveitada implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private Descarte descarte;
    private final Peca peca;
    private final int quantidade;

    public PecaReaproveitada(Peca peca, int quantidade) throws DadosInvalidosException {
        if (peca == null) throw new DadosInvalidosException("A peca reaproveitada e obrigatoria.");
        this.peca = peca;
        this.quantidade = Validacao.positivo(quantidade, "quantidade reaproveitada");
    }
    void vincular(Descarte descarte) { this.descarte = descarte; }
    public Descarte getDescarte() { return descarte; }
    public Peca getPeca() { return peca; }
    public int getQuantidade() { return quantidade; }
}
