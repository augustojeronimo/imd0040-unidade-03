package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Perfil que administra tecnicos, instituicoes e doacoes. */
public class Administrador extends Usuario {
    private static final long serialVersionUID = 1L;
    private String cargo;
    private final List<Doacao> doacoes = new ArrayList<>();

    public Administrador(int id, String nome, String login, String senha, String cargo)
            throws DadosInvalidosException {
        super(id, nome, login, senha);
        this.cargo = Validacao.texto(cargo, "cargo");
    }

    Administrador(int id, String nome, String login, String senhaHash, boolean ativo,
                  boolean deveAlterarSenha, String cargo) throws DadosInvalidosException {
        super(id, nome, login, senhaHash, ativo, deveAlterarSenha);
        this.cargo = Validacao.texto(cargo, "cargo");
    }

    void adicionarDoacao(Doacao doacao) { if (!doacoes.contains(doacao)) doacoes.add(doacao); }
    public List<Doacao> getDoacoes() { return Collections.unmodifiableList(doacoes); }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) throws DadosInvalidosException {
        this.cargo = Validacao.texto(cargo, "cargo");
    }
    @Override public String getPerfil() { return "Administrador"; }
}
