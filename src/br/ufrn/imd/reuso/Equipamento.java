package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Equipamento cadastrado, recuperado, descartado ou doado. */
public class Equipamento extends Material {
    private static final long serialVersionUID = 1L;
    private final String numeroSerie;
    private String marca;
    private String modelo;
    private CategoriaEquipamento categoria;
    private EstadoEquipamento estado = EstadoEquipamento.CADASTRADO;
    private final List<Recuperacao> recuperacoes = new ArrayList<>();
    private Doacao doacao;

    public Equipamento(int id, String descricao, String numeroSerie, String marca, String modelo,
                       CategoriaEquipamento categoria) throws DadosInvalidosException {
        super(id, descricao);
        this.numeroSerie = Validacao.texto(numeroSerie, "numero de serie");
        this.marca = Validacao.texto(marca, "marca");
        this.modelo = Validacao.texto(modelo, "modelo");
        if (categoria == null) throw new DadosInvalidosException("A categoria e obrigatoria.");
        this.categoria = categoria;
    }

    Equipamento(int id, String descricao, java.time.LocalDate dataCadastro, String numeroSerie,
                String marca, String modelo, CategoriaEquipamento categoria, EstadoEquipamento estado)
            throws DadosInvalidosException {
        super(id, descricao, dataCadastro);
        this.numeroSerie = Validacao.texto(numeroSerie, "numero de serie");
        this.marca = Validacao.texto(marca, "marca");
        this.modelo = Validacao.texto(modelo, "modelo");
        if (categoria == null || estado == null) throw new DadosInvalidosException("Categoria e estado sao obrigatorios.");
        this.categoria = categoria;
        this.estado = estado;
    }

    private void alterarEstado(EstadoEquipamento novo) throws TransicaoEstadoInvalidaException {
        if (!estado.podeIrPara(novo)) {
            throw new TransicaoEstadoInvalidaException("O equipamento #" + getId() + " nao pode passar de '"
                    + estado + "' para '" + novo + "'.");
        }
        estado = novo;
    }

    void iniciarRecuperacao(Recuperacao recuperacao) throws TransicaoEstadoInvalidaException {
        alterarEstado(EstadoEquipamento.EM_RECUPERACAO);
        restaurarRecuperacao(recuperacao);
    }
    void restaurarRecuperacao(Recuperacao recuperacao) {
        if (!recuperacoes.contains(recuperacao)) recuperacoes.add(recuperacao);
    }
    void restaurarDoacao(Doacao doacao) { this.doacao = doacao; }
    void cancelarRecuperacao() throws TransicaoEstadoInvalidaException {
        alterarEstado(EstadoEquipamento.CADASTRADO);
    }
    void marcarDisponivel() throws TransicaoEstadoInvalidaException {
        alterarEstado(EstadoEquipamento.DISPONIVEL);
    }
    void descartar() throws TransicaoEstadoInvalidaException {
        alterarEstado(EstadoEquipamento.DESCARTADO);
    }
    void marcarDoado(Doacao doacao) throws TransicaoEstadoInvalidaException {
        alterarEstado(EstadoEquipamento.DOADO);
        this.doacao = doacao;
    }

    // Polimorfismo 1: regras de remocao e edicao especificas de equipamento.
    @Override public void validarRemocao() throws RemocaoNaoPermitidaException {
        if (estado != EstadoEquipamento.CADASTRADO || !recuperacoes.isEmpty()) {
            throw new RemocaoNaoPermitidaException("O equipamento #" + getId()
                    + " esta em uso ou possui historico e nao pode ser removido.");
        }
    }
    @Override public void validarEdicao() throws OperacaoNaoPermitidaException {
        if (estado.isFinal()) {
            throw new OperacaoNaoPermitidaException("Equipamentos descartados ou doados nao podem ser editados.");
        }
    }
    @Override public String getTipoMaterial() { return "Equipamento"; }

    public Recuperacao getRecuperacaoEmAndamento() {
        for (Recuperacao r : recuperacoes) if (r.isEmAndamento()) return r;
        return null;
    }
    public boolean isDisponivelParaDoacao() {
        return estado == EstadoEquipamento.DISPONIVEL && doacao == null;
    }
    public List<Recuperacao> getRecuperacoes() { return Collections.unmodifiableList(recuperacoes); }
    public Doacao getDoacao() { return doacao; }
    public EstadoEquipamento getEstado() { return estado; }
    public String getNumeroSerie() { return numeroSerie; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) throws NegocioException {
        validarEdicao();
        this.marca = Validacao.texto(marca, "marca");
    }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) throws NegocioException {
        validarEdicao();
        this.modelo = Validacao.texto(modelo, "modelo");
    }
    public CategoriaEquipamento getCategoria() { return categoria; }
    public void setCategoria(CategoriaEquipamento categoria) throws NegocioException {
        validarEdicao();
        if (categoria == null) throw new DadosInvalidosException("A categoria e obrigatoria.");
        this.categoria = categoria;
    }
}
