package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Perfil que cadastra materiais e realiza recuperacoes. */
public class Tecnico extends Usuario {
    private static final long serialVersionUID = 1L;
    private final String matricula;
    private String especialidade;
    private int limiteRecuperacoesSimultaneas;
    private final List<Recuperacao> recuperacoes = new ArrayList<>();

    public Tecnico(int id, String nome, String login, String senha, String matricula,
                   String especialidade, int limite) throws DadosInvalidosException {
        super(id, nome, login, senha);
        this.matricula = Validacao.texto(matricula, "matricula");
        this.especialidade = Validacao.texto(especialidade, "especialidade");
        this.limiteRecuperacoesSimultaneas = Validacao.positivo(limite, "limite de recuperacoes");
    }

    Tecnico(int id, String nome, String login, String senhaHash, boolean ativo,
            boolean deveAlterarSenha, String matricula, String especialidade, int limite)
            throws DadosInvalidosException {
        super(id, nome, login, senhaHash, ativo, deveAlterarSenha);
        this.matricula = Validacao.texto(matricula, "matricula");
        this.especialidade = Validacao.texto(especialidade, "especialidade");
        this.limiteRecuperacoesSimultaneas = Validacao.positivo(limite, "limite de recuperacoes");
    }

    public int getRecuperacoesEmAndamento() {
        int total = 0;
        for (Recuperacao r : recuperacoes) if (r.isEmAndamento()) total++;
        return total;
    }

    public boolean podeAssumirRecuperacao() {
        return isAtivo() && getRecuperacoesEmAndamento() < limiteRecuperacoesSimultaneas;
    }

    @Override
    protected void validarInativacao() throws RemocaoNaoPermitidaException {
        if (getRecuperacoesEmAndamento() > 0) {
            throw new RemocaoNaoPermitidaException(
                    "O tecnico tem recuperacoes em andamento. Conclua ou cancele antes de inativa-lo.");
        }
    }

    public void validarRemocao() throws RemocaoNaoPermitidaException {
        validarInativacao();
        if (!recuperacoes.isEmpty()) {
            throw new RemocaoNaoPermitidaException(
                    "O tecnico possui historico e nao pode ser removido; utilize a inativacao.");
        }
    }

    void adicionarRecuperacao(Recuperacao recuperacao) {
        if (!recuperacoes.contains(recuperacao)) recuperacoes.add(recuperacao);
    }
    public List<Recuperacao> getRecuperacoes() { return Collections.unmodifiableList(recuperacoes); }
    public String getMatricula() { return matricula; }
    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) throws DadosInvalidosException {
        this.especialidade = Validacao.texto(especialidade, "especialidade");
    }
    public int getLimiteRecuperacoesSimultaneas() { return limiteRecuperacoesSimultaneas; }
    public void setLimiteRecuperacoesSimultaneas(int limite) throws DadosInvalidosException {
        this.limiteRecuperacoesSimultaneas = Validacao.positivo(limite, "limite de recuperacoes");
    }
    @Override public String getPerfil() { return "Tecnico"; }
}
