package br.ufrn.imd.reuso;

import java.time.LocalDate;

/* Classe abstrata: Equipamento e Peca compartilham dados, mas aplicam regras diferentes. */
public abstract class Material implements Identificavel {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String descricao;
    private final LocalDate dataCadastro;

    protected Material(int id, String descricao) throws DadosInvalidosException {
        this(id, descricao, LocalDate.now());
    }

    protected Material(int id, String descricao, LocalDate dataCadastro) throws DadosInvalidosException {
        this.id = id;
        this.descricao = Validacao.texto(descricao, "descricao");
        if (dataCadastro == null) throw new DadosInvalidosException("A data de cadastro e obrigatoria.");
        this.dataCadastro = dataCadastro;
    }

    public abstract void validarRemocao() throws RemocaoNaoPermitidaException;
    public abstract void validarEdicao() throws OperacaoNaoPermitidaException;
    public abstract String getTipoMaterial();

    @Override public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) throws NegocioException {
        validarEdicao();
        this.descricao = Validacao.texto(descricao, "descricao");
    }
    public LocalDate getDataCadastro() { return dataCadastro; }
}
