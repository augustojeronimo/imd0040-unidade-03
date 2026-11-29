package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Peca com quantidade em estoque. A quantidade muda por entrada, consumo ou reaproveitamento. */
public class Peca extends Material {
    private static final long serialVersionUID = 1L;
    private TipoPeca tipo;
    private int quantidade;
    private int estoqueMinimo;
    private final List<PecaUtilizada> utilizacoes = new ArrayList<>();
    private final List<PecaReaproveitada> reaproveitamentos = new ArrayList<>();

    public Peca(int id, String descricao, TipoPeca tipo, int quantidade, int estoqueMinimo)
            throws DadosInvalidosException {
        super(id, descricao);
        if (tipo == null) throw new DadosInvalidosException("O tipo da peca e obrigatorio.");
        this.tipo = tipo;
        this.quantidade = Validacao.naoNegativo(quantidade, "quantidade");
        this.estoqueMinimo = Validacao.naoNegativo(estoqueMinimo, "estoque minimo");
    }

    Peca(int id, String descricao, java.time.LocalDate dataCadastro, TipoPeca tipo,
         int quantidade, int estoqueMinimo) throws DadosInvalidosException {
        super(id, descricao, dataCadastro);
        if (tipo == null) throw new DadosInvalidosException("O tipo da peca e obrigatorio.");
        this.tipo = tipo;
        this.quantidade = Validacao.naoNegativo(quantidade, "quantidade");
        this.estoqueMinimo = Validacao.naoNegativo(estoqueMinimo, "estoque minimo");
    }

    public void adicionar(int quantidade) throws DadosInvalidosException {
        Validacao.positivo(quantidade, "quantidade");
        this.quantidade += quantidade;
    }
    void consumir(int quantidade) throws NegocioException {
        Validacao.positivo(quantidade, "quantidade");
        if (!possuiDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para '" + getDescricao()
                    + "': solicitado " + quantidade + ", disponivel " + this.quantidade + ".");
        }
        this.quantidade -= quantidade;
    }
    public boolean possuiDisponivel(int quantidade) { return quantidade <= this.quantidade; }
    public boolean estaAbaixoDoMinimo() { return quantidade <= estoqueMinimo; }
    public boolean correspondeA(String descricao, TipoPeca tipo) {
        return this.tipo == tipo && Validacao.normalizar(getDescricao()).equals(Validacao.normalizar(descricao));
    }
    public boolean possuiMovimentacoes() { return !utilizacoes.isEmpty() || !reaproveitamentos.isEmpty(); }
    void registrarUtilizacao(PecaUtilizada item) { utilizacoes.add(item); }
    void registrarReaproveitamento(PecaReaproveitada item) { reaproveitamentos.add(item); }

    // Polimorfismo 1: uma peca so pode ser removida se nunca foi movimentada.
    @Override public void validarRemocao() throws RemocaoNaoPermitidaException {
        if (possuiMovimentacoes()) {
            throw new RemocaoNaoPermitidaException("A peca ja foi utilizada ou reaproveitada e nao pode ser removida.");
        }
    }
    @Override public void validarEdicao() throws OperacaoNaoPermitidaException {
        if (possuiMovimentacoes()) {
            throw new OperacaoNaoPermitidaException(
                    "A peca ja foi movimentada; somente o estoque minimo pode ser alterado.");
        }
    }
    @Override public String getTipoMaterial() { return "Peca"; }

    public List<PecaUtilizada> getUtilizacoes() { return Collections.unmodifiableList(utilizacoes); }
    public List<PecaReaproveitada> getReaproveitamentos() {
        return Collections.unmodifiableList(reaproveitamentos);
    }
    public TipoPeca getTipo() { return tipo; }
    public void setTipo(TipoPeca tipo) throws NegocioException {
        validarEdicao();
        if (tipo == null) throw new DadosInvalidosException("O tipo da peca e obrigatorio.");
        this.tipo = tipo;
    }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) throws DadosInvalidosException {
        this.estoqueMinimo = Validacao.naoNegativo(estoqueMinimo, "estoque minimo");
    }
}
