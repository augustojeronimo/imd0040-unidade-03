package br.ufrn.imd.reuso;

/* Classe abstrata com os dados e comportamentos comuns aos dois perfis. */
public abstract class Usuario implements Identificavel {
    private static final long serialVersionUID = 1L;
    private static final int TAMANHO_MINIMO_SENHA = 4;

    private final int id;
    private String nome;
    private final String login;
    private String senhaHash;
    private boolean ativo = true;
    private boolean deveAlterarSenha = true;

    protected Usuario(int id, String nome, String login, String senhaInicial) throws DadosInvalidosException {
        this.id = id;
        this.nome = Validacao.texto(nome, "nome");
        String loginLimpo = Validacao.texto(login, "login");
        if (loginLimpo.contains(" ")) {
            throw new DadosInvalidosException("O login nao pode conter espacos.");
        }
        this.login = loginLimpo.toLowerCase();
        this.senhaHash = criarHashSenha(senhaInicial);
    }

    protected Usuario(int id, String nome, String login, String senhaHash,
                      boolean ativo, boolean deveAlterarSenha) throws DadosInvalidosException {
        this.id = id;
        this.nome = Validacao.texto(nome, "nome");
        String loginLimpo = Validacao.texto(login, "login");
        if (loginLimpo.contains(" ")) {
            throw new DadosInvalidosException("O login nao pode conter espacos.");
        }
        this.login = loginLimpo.toLowerCase();
        this.senhaHash = Validacao.texto(senhaHash, "hash da senha");
        this.ativo = ativo;
        this.deveAlterarSenha = deveAlterarSenha;
    }

    private String criarHashSenha(String senha) throws DadosInvalidosException {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new DadosInvalidosException("A senha deve ter pelo menos "
                    + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        return Validacao.gerarHash(senha);
    }

    public void autenticar(String senha) throws CredenciaisInvalidasException {
        if (!Validacao.conferirSenha(senha, senhaHash)) {
            throw new CredenciaisInvalidasException("Login ou senha invalidos.");
        }
        if (!ativo) {
            throw new CredenciaisInvalidasException("Usuario inativo. Procure um administrador.");
        }
    }

    public void alterarSenha(String senhaAtual, String novaSenha)
            throws CredenciaisInvalidasException, DadosInvalidosException {
        if (!Validacao.conferirSenha(senhaAtual, senhaHash)) {
            throw new CredenciaisInvalidasException("Senha atual incorreta.");
        }
        if (novaSenha != null && novaSenha.equals(senhaAtual)) {
            throw new DadosInvalidosException("A nova senha deve ser diferente da atual.");
        }
        senhaHash = criarHashSenha(novaSenha);
        deveAlterarSenha = false;
    }

    public void inativar() throws RemocaoNaoPermitidaException, OperacaoNaoPermitidaException {
        if (!ativo) throw new OperacaoNaoPermitidaException("O usuario ja esta inativo.");
        validarInativacao();
        ativo = false;
    }

    public void reativar() throws OperacaoNaoPermitidaException {
        if (ativo) throw new OperacaoNaoPermitidaException("O usuario ja esta ativo.");
        ativo = true;
    }

    protected void validarInativacao() throws RemocaoNaoPermitidaException { }
    public abstract String getPerfil();

    @Override public int getId() { return id; }
    String getSenhaHash() { return senhaHash; }
    void restaurarEstado(boolean ativo, boolean deveAlterarSenha) {
        this.ativo = ativo;
        this.deveAlterarSenha = deveAlterarSenha;
    }
    public String getNome() { return nome; }
    public void setNome(String nome) throws DadosInvalidosException { this.nome = Validacao.texto(nome, "nome"); }
    public String getLogin() { return login; }
    public boolean isAtivo() { return ativo; }
    public boolean isDeveAlterarSenha() { return deveAlterarSenha; }
}
