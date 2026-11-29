package br.ufrn.imd.reuso;

/* Registra qual peca e quantas unidades foram consumidas em uma recuperacao. */
public class PecaUtilizada implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private Recuperacao recuperacao;
    private final Peca peca;
    private final int quantidade;

    public PecaUtilizada(Peca peca, int quantidade) throws DadosInvalidosException {
        if (peca == null) throw new DadosInvalidosException("A peca e obrigatoria.");
        this.peca = peca;
        this.quantidade = Validacao.positivo(quantidade, "quantidade utilizada");
    }
    void vincular(Recuperacao recuperacao) { this.recuperacao = recuperacao; }
    public Recuperacao getRecuperacao() { return recuperacao; }
    public Peca getPeca() { return peca; }
    public int getQuantidade() { return quantidade; }
}
