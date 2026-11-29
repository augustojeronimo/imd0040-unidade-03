package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Instituicao que pode receber equipamentos recuperados. */
public class InstituicaoBeneficiada implements Identificavel {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private String contato;
    private boolean ativa = true;
    private final List<Doacao> doacoes = new ArrayList<>();

    public InstituicaoBeneficiada(int id, String nome, String cnpj, String endereco, String contato)
            throws DadosInvalidosException {
        this.id = id;
        setNome(nome);
        setCnpj(cnpj);
        setEndereco(endereco);
        setContato(contato);
    }

    InstituicaoBeneficiada(int id, String nome, String cnpj, String endereco,
                           String contato, boolean ativa) throws DadosInvalidosException {
        this(id, nome, cnpj, endereco, contato);
        this.ativa = ativa;
    }

    public boolean podeReceberDoacao() { return ativa; }
    public void inativar() throws OperacaoNaoPermitidaException {
        if (!ativa) throw new OperacaoNaoPermitidaException("A instituicao ja esta inativa.");
        ativa = false;
    }
    public void reativar() throws OperacaoNaoPermitidaException {
        if (ativa) throw new OperacaoNaoPermitidaException("A instituicao ja esta ativa.");
        ativa = true;
    }
    public void validarRemocao() throws RemocaoNaoPermitidaException {
        if (!doacoes.isEmpty()) {
            throw new RemocaoNaoPermitidaException(
                    "A instituicao possui doacoes registradas e nao pode ser removida; utilize a inativacao.");
        }
    }
    void adicionarDoacao(Doacao doacao) { if (!doacoes.contains(doacao)) doacoes.add(doacao); }
    public List<Doacao> getDoacoes() { return Collections.unmodifiableList(doacoes); }
    public int getTotalEquipamentosRecebidos() {
        int total = 0;
        for (Doacao doacao : doacoes) total += doacao.getQuantidadeEquipamentos();
        return total;
    }

    @Override public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) throws DadosInvalidosException { this.nome = Validacao.texto(nome, "nome"); }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) throws DadosInvalidosException {
        String digitos = Validacao.texto(cnpj, "CNPJ").replaceAll("\\D", "");
        if (digitos.length() != 14) throw new DadosInvalidosException("O CNPJ deve conter 14 digitos.");
        this.cnpj = digitos;
    }
    public String getCnpjFormatado() {
        return cnpj.substring(0, 2) + "." + cnpj.substring(2, 5) + "." + cnpj.substring(5, 8)
                + "/" + cnpj.substring(8, 12) + "-" + cnpj.substring(12);
    }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) throws DadosInvalidosException {
        this.endereco = Validacao.texto(endereco, "endereco");
    }
    public String getContato() { return contato; }
    public void setContato(String contato) throws DadosInvalidosException {
        this.contato = Validacao.texto(contato, "contato");
    }
    public boolean isAtiva() { return ativa; }
}
