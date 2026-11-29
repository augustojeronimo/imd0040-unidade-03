package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * Fachada principal da aplicacao. Aqui ficam as operacoes, as permissoes e as regras
 * que envolvem mais de uma entidade. A interface Menu apenas coleta e mostra os dados.
 */
public class Sistema {
    public static final String LOGIN_ADMIN_PADRAO = "admin";
    public static final String SENHA_ADMIN_PADRAO = "admin";

    private final DadosSistema dados;
    private final Persistencia persistencia;
    private Usuario usuarioLogado;

    public Sistema(DadosSistema dados, Persistencia persistencia) {
        this.dados = dados;
        this.persistencia = persistencia;
    }

    public boolean criarAdministradorPadrao() throws NegocioException {
        if (!dados.getUsuarios().isEmpty()) return false;
        Administrador admin = new Administrador(dados.gerarId(), "Administrador", LOGIN_ADMIN_PADRAO,
                SENHA_ADMIN_PADRAO, "Administrador do sistema");
        dados.getUsuarios().add(admin);
        salvar();
        return true;
    }

    public Usuario login(String login, String senha) throws NegocioException {
        String procurado = login == null ? "" : login.trim().toLowerCase();
        Usuario encontrado = null;
        for (Usuario usuario : dados.getUsuarios()) {
            if (usuario.getLogin().equals(procurado)) {
                encontrado = usuario;
                break;
            }
        }
        if (encontrado == null) throw new CredenciaisInvalidasException("Login ou senha invalidos.");
        encontrado.autenticar(senha);
        usuarioLogado = encontrado;
        return encontrado;
    }

    public void logout() { usuarioLogado = null; }
    public Usuario getUsuarioLogado() { return usuarioLogado; }

    public void alterarMinhaSenha(String atual, String nova) throws NegocioException {
        Usuario usuario = exigirLogado();
        usuario.alterarSenha(atual, nova);
        salvar();
    }

    private Usuario exigirLogado() throws AcessoNegadoException {
        if (usuarioLogado == null) throw new AcessoNegadoException("Nenhum usuario esta autenticado.");
        return usuarioLogado;
    }

    private Usuario exigirSenhaAlterada() throws AcessoNegadoException {
        Usuario usuario = exigirLogado();
        if (usuario.isDeveAlterarSenha()) {
            throw new AcessoNegadoException("Altere a senha antes de utilizar as outras funcoes.");
        }
        return usuario;
    }

    private Administrador exigirAdministrador() throws AcessoNegadoException {
        Usuario usuario = exigirSenhaAlterada();
        if (!(usuario instanceof Administrador)) {
            throw new AcessoNegadoException("Esta funcao e exclusiva do administrador.");
        }
        return (Administrador) usuario;
    }

    private Tecnico exigirTecnico() throws AcessoNegadoException {
        Usuario usuario = exigirSenhaAlterada();
        if (!(usuario instanceof Tecnico)) {
            throw new AcessoNegadoException("Esta funcao e exclusiva dos tecnicos.");
        }
        return (Tecnico) usuario;
    }

    private void salvar() throws PersistenciaException { persistencia.salvar(dados); }

    // ---------------------------------------------------------------------
    // Tecnicos - RF03
    // ---------------------------------------------------------------------

    public List<Tecnico> listarTecnicos() throws NegocioException {
        exigirAdministrador();
        return new ArrayList<>(dados.getTecnicos());
    }

    public Tecnico buscarTecnico(int id) throws NegocioException {
        exigirAdministrador();
        for (Tecnico tecnico : dados.getTecnicos()) if (tecnico.getId() == id) return tecnico;
        throw new EntidadeNaoEncontradaException("Tecnico #" + id + " nao encontrado.");
    }

    public Tecnico cadastrarTecnico(String nome, String login, String senha, String matricula,
                                    String especialidade, int limite) throws NegocioException {
        exigirAdministrador();
        String loginNormalizado = Validacao.texto(login, "login").toLowerCase();
        for (Usuario usuario : dados.getUsuarios()) {
            if (usuario.getLogin().equals(loginNormalizado)) {
                throw new DadosInvalidosException("Esse login ja esta em uso.");
            }
        }
        String matriculaLimpa = Validacao.texto(matricula, "matricula");
        for (Tecnico tecnico : dados.getTecnicos()) {
            if (tecnico.getMatricula().equalsIgnoreCase(matriculaLimpa)) {
                throw new DadosInvalidosException("Ja existe um tecnico com essa matricula.");
            }
        }
        Tecnico novo = new Tecnico(dados.gerarId(), nome, loginNormalizado, senha,
                matriculaLimpa, especialidade, limite);
        dados.getUsuarios().add(novo);
        salvar();
        return novo;
    }

    public void editarTecnico(int id, String nome, String especialidade, int limite) throws NegocioException {
        Tecnico tecnico = buscarTecnico(id);
        // Validar os campos antes de alterar o objeto evita uma edicao pela metade.
        String nomeValidado = Validacao.texto(nome, "nome");
        String especialidadeValidada = Validacao.texto(especialidade, "especialidade");
        Validacao.positivo(limite, "limite de recuperacoes");
        tecnico.setNome(nomeValidado);
        tecnico.setEspecialidade(especialidadeValidada);
        tecnico.setLimiteRecuperacoesSimultaneas(limite);
        salvar();
    }

    public void inativarTecnico(int id) throws NegocioException {
        buscarTecnico(id).inativar();
        salvar();
    }

    public void reativarTecnico(int id) throws NegocioException {
        buscarTecnico(id).reativar();
        salvar();
    }

    public void removerTecnico(int id) throws NegocioException {
        Tecnico tecnico = buscarTecnico(id);
        tecnico.validarRemocao();
        dados.getUsuarios().remove(tecnico);
        salvar();
    }

    // ---------------------------------------------------------------------
    // Instituicoes - RF04 e RF13
    // ---------------------------------------------------------------------

    public List<InstituicaoBeneficiada> listarInstituicoes() throws NegocioException {
        exigirAdministrador();
        return new ArrayList<>(dados.getInstituicoes());
    }

    public InstituicaoBeneficiada buscarInstituicao(int id) throws NegocioException {
        exigirAdministrador();
        for (InstituicaoBeneficiada instituicao : dados.getInstituicoes()) {
            if (instituicao.getId() == id) return instituicao;
        }
        throw new EntidadeNaoEncontradaException("Instituicao #" + id + " nao encontrada.");
    }

    public InstituicaoBeneficiada cadastrarInstituicao(String nome, String cnpj, String endereco, String contato)
            throws NegocioException {
        exigirAdministrador();
        InstituicaoBeneficiada nova = new InstituicaoBeneficiada(
                dados.gerarId(), nome, cnpj, endereco, contato);
        verificarCnpjUnico(nova.getCnpj(), -1);
        dados.getInstituicoes().add(nova);
        salvar();
        return nova;
    }

    public void editarInstituicao(int id, String nome, String cnpj, String endereco, String contato)
            throws NegocioException {
        InstituicaoBeneficiada instituicao = buscarInstituicao(id);
        String nomeValido = Validacao.texto(nome, "nome");
        String enderecoValido = Validacao.texto(endereco, "endereco");
        String contatoValido = Validacao.texto(contato, "contato");
        // Valida o CNPJ em um objeto temporario antes de alterar a instituicao atual.
        InstituicaoBeneficiada teste = new InstituicaoBeneficiada(-1, nomeValido, cnpj, enderecoValido, contatoValido);
        verificarCnpjUnico(teste.getCnpj(), id);
        instituicao.setNome(nomeValido);
        instituicao.setCnpj(teste.getCnpj());
        instituicao.setEndereco(enderecoValido);
        instituicao.setContato(contatoValido);
        salvar();
    }

    private void verificarCnpjUnico(String cnpj, int idAtual) throws DadosInvalidosException {
        for (InstituicaoBeneficiada instituicao : dados.getInstituicoes()) {
            if (instituicao.getId() != idAtual && instituicao.getCnpj().equals(cnpj)) {
                throw new DadosInvalidosException("Ja existe uma instituicao com esse CNPJ.");
            }
        }
    }

    public void inativarInstituicao(int id) throws NegocioException {
        buscarInstituicao(id).inativar();
        salvar();
    }

    public void reativarInstituicao(int id) throws NegocioException {
        buscarInstituicao(id).reativar();
        salvar();
    }

    public void removerInstituicao(int id) throws NegocioException {
        InstituicaoBeneficiada instituicao = buscarInstituicao(id);
        instituicao.validarRemocao();
        dados.getInstituicoes().remove(instituicao);
        salvar();
    }

    // ---------------------------------------------------------------------
    // Materiais e estoque - RF05 a RF08
    // ---------------------------------------------------------------------

    public List<Material> listarMateriais() throws NegocioException {
        exigirTecnico();
        return new ArrayList<>(dados.getMateriais());
    }

    public List<Peca> listarPecas() throws NegocioException {
        exigirTecnico();
        return new ArrayList<>(dados.getPecas());
    }

    public Material buscarMaterial(int id) throws NegocioException {
        exigirTecnico();
        for (Material material : dados.getMateriais()) if (material.getId() == id) return material;
        throw new EntidadeNaoEncontradaException("Material #" + id + " nao encontrado.");
    }

    public Equipamento cadastrarEquipamento(String descricao, String numeroSerie, String marca,
                                            String modelo, CategoriaEquipamento categoria) throws NegocioException {
        exigirTecnico();
        String serie = Validacao.texto(numeroSerie, "numero de serie");
        for (Equipamento equipamento : dados.getEquipamentos()) {
            if (equipamento.getNumeroSerie().equalsIgnoreCase(serie)) {
                throw new DadosInvalidosException("Ja existe equipamento com esse numero de serie.");
            }
        }
        Equipamento novo = new Equipamento(dados.gerarId(), descricao, serie, marca, modelo, categoria);
        dados.getMateriais().add(novo);
        salvar();
        return novo;
    }

    public Peca cadastrarPeca(String descricao, TipoPeca tipo, int quantidade, int estoqueMinimo)
            throws NegocioException {
        exigirTecnico();
        Peca nova = new Peca(dados.gerarId(), descricao, tipo, quantidade, estoqueMinimo);
        dados.getMateriais().add(nova);
        salvar();
        return nova;
    }

    public void editarEquipamento(int id, String descricao, String marca, String modelo,
                                  CategoriaEquipamento categoria) throws NegocioException {
        Material material = buscarMaterial(id);
        if (!(material instanceof Equipamento)) {
            throw new DadosInvalidosException("O material informado nao e um equipamento.");
        }
        Equipamento equipamento = (Equipamento) material;
        equipamento.validarEdicao();
        String descricaoValida = Validacao.texto(descricao, "descricao");
        String marcaValida = Validacao.texto(marca, "marca");
        String modeloValido = Validacao.texto(modelo, "modelo");
        if (categoria == null) throw new DadosInvalidosException("A categoria e obrigatoria.");
        equipamento.setDescricao(descricaoValida);
        equipamento.setMarca(marcaValida);
        equipamento.setModelo(modeloValido);
        equipamento.setCategoria(categoria);
        salvar();
    }

    public void editarPeca(int id, String descricao, TipoPeca tipo, int estoqueMinimo) throws NegocioException {
        Material material = buscarMaterial(id);
        if (!(material instanceof Peca)) throw new DadosInvalidosException("O material informado nao e uma peca.");
        Peca peca = (Peca) material;
        peca.validarEdicao();
        String descricaoValida = Validacao.texto(descricao, "descricao");
        Validacao.naoNegativo(estoqueMinimo, "estoque minimo");
        peca.setDescricao(descricaoValida);
        peca.setTipo(tipo);
        peca.setEstoqueMinimo(estoqueMinimo);
        salvar();
    }

    public void removerMaterial(int id) throws NegocioException {
        Material material = buscarMaterial(id);
        // Chamada polimorfica: cada tipo de material verifica suas proprias regras.
        material.validarRemocao();
        dados.getMateriais().remove(material);
        salvar();
    }

    public void registrarEntradaEstoque(int pecaId, int quantidade) throws NegocioException {
        Material material = buscarMaterial(pecaId);
        if (!(material instanceof Peca)) throw new DadosInvalidosException("O id informado nao pertence a uma peca.");
        ((Peca) material).adicionar(quantidade);
        salvar();
    }

    // ---------------------------------------------------------------------
    // Recuperacoes e descartes - RF09 a RF12
    // ---------------------------------------------------------------------

    public Recuperacao iniciarRecuperacao(int equipamentoId) throws NegocioException {
        Tecnico tecnico = exigirTecnico();
        Equipamento equipamento = buscarEquipamento(equipamentoId);
        Recuperacao recuperacao = new Recuperacao(dados.gerarId(), tecnico, equipamento);
        recuperacao.executar();
        dados.getOperacoes().add(recuperacao);
        salvar();
        return recuperacao;
    }

    public List<Recuperacao> minhasRecuperacoes() throws NegocioException {
        Tecnico tecnico = exigirTecnico();
        return recuperacoesDoTecnico(tecnico);
    }

    private List<Recuperacao> recuperacoesDoTecnico(Tecnico tecnico) {
        List<Recuperacao> resultado = new ArrayList<>();
        for (Recuperacao recuperacao : tecnico.getRecuperacoes()) {
            if (recuperacao.isEmAndamento()) resultado.add(recuperacao);
        }
        return resultado;
    }

    public void cancelarRecuperacao(int recuperacaoId) throws NegocioException {
        Recuperacao recuperacao = buscarRecuperacao(recuperacaoId);
        recuperacao.cancelar((Tecnico) usuarioLogado);
        salvar();
    }

    public List<Peca> concluirComSucesso(int recuperacaoId, Map<Integer, Integer> consumo) throws NegocioException {
        Recuperacao recuperacao = buscarRecuperacao(recuperacaoId);
        List<PecaUtilizada> itens = montarPecasUtilizadas(consumo);
        recuperacao.concluirComSucesso((Tecnico) usuarioLogado, itens);
        salvar();
        Set<Peca> abaixoDoMinimo = new LinkedHashSet<>();
        for (PecaUtilizada item : itens) {
            if (item.getPeca().estaAbaixoDoMinimo()) abaixoDoMinimo.add(item.getPeca());
        }
        return new ArrayList<>(abaixoDoMinimo);
    }

    public static class ItemReaproveitamento {
        private final String descricao;
        private final TipoPeca tipo;
        private final int quantidade;

        public ItemReaproveitamento(String descricao, TipoPeca tipo, int quantidade) {
            this.descricao = descricao;
            this.tipo = tipo;
            this.quantidade = quantidade;
        }
    }

    public Descarte registrarDescarte(int recuperacaoId, String motivo, Map<Integer, Integer> consumo,
                                      List<ItemReaproveitamento> reaproveitamentos) throws NegocioException {
        Recuperacao recuperacao = buscarRecuperacao(recuperacaoId);
        List<PecaUtilizada> itensUtilizados = montarPecasUtilizadas(consumo);
        List<Peca> pecasNovas = new ArrayList<>();
        List<PecaReaproveitada> itensReaproveitados = new ArrayList<>();

        // Peças iguais (descricao normalizada + tipo) usam o mesmo registro de estoque (RN14).
        for (ItemReaproveitamento item : reaproveitamentos) {
            String descricao = Validacao.texto(item.descricao, "descricao da peca reaproveitada");
            Validacao.positivo(item.quantidade, "quantidade reaproveitada");
            if (item.tipo == null) throw new DadosInvalidosException("O tipo da peca reaproveitada e obrigatorio.");
            Peca peca = localizarPecaCorrespondente(descricao, item.tipo, pecasNovas);
            if (peca == null) {
                peca = new Peca(dados.gerarId(), descricao, item.tipo, 0, 0);
                pecasNovas.add(peca);
            }
            itensReaproveitados.add(new PecaReaproveitada(peca, item.quantidade));
        }

        Descarte descarte = new Descarte(dados.gerarId(), recuperacao, motivo,
                itensUtilizados, itensReaproveitados);
        descarte.executar(); // valida todas as regras antes de debitar estoque ou alterar estados
        dados.getOperacoes().add(descarte);
        dados.getMateriais().addAll(pecasNovas);
        salvar();
        return descarte;
    }

    public Peca localizarPecaCorrespondente(String descricao, TipoPeca tipo) throws NegocioException {
        exigirTecnico();
        return localizarPecaCorrespondente(descricao, tipo, new ArrayList<>());
    }

    private Peca localizarPecaCorrespondente(String descricao, TipoPeca tipo, List<Peca> extras) {
        for (Peca peca : dados.getPecas()) if (peca.correspondeA(descricao, tipo)) return peca;
        for (Peca peca : extras) if (peca.correspondeA(descricao, tipo)) return peca;
        return null;
    }

    private List<PecaUtilizada> montarPecasUtilizadas(Map<Integer, Integer> consumo) throws NegocioException {
        List<PecaUtilizada> itens = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : consumo.entrySet()) {
            Material material = null;
            for (Material item : dados.getMateriais()) if (item.getId() == entrada.getKey()) material = item;
            if (!(material instanceof Peca)) {
                throw new EntidadeNaoEncontradaException("Peca #" + entrada.getKey() + " nao encontrada.");
            }
            itens.add(new PecaUtilizada((Peca) material, entrada.getValue()));
        }
        return itens;
    }

    private Recuperacao buscarRecuperacao(int id) throws NegocioException {
        Tecnico tecnico = exigirTecnico();
        for (Recuperacao recuperacao : dados.getRecuperacoes()) {
            if (recuperacao.getId() == id) {
                recuperacao.verificarResponsavel(tecnico);
                if (!recuperacao.isEmAndamento()) {
                    throw new TransicaoEstadoInvalidaException("A recuperacao ja foi encerrada.");
                }
                return recuperacao;
            }
        }
        throw new EntidadeNaoEncontradaException("Recuperacao #" + id + " nao encontrada.");
    }

    private Equipamento buscarEquipamento(int id) throws NegocioException {
        for (Equipamento equipamento : dados.getEquipamentos()) if (equipamento.getId() == id) return equipamento;
        throw new EntidadeNaoEncontradaException("Equipamento #" + id + " nao encontrado.");
    }

    // ---------------------------------------------------------------------
    // Doacoes e consultas - RF14 e RF15
    // ---------------------------------------------------------------------

    public List<Equipamento> equipamentosDisponiveis(CategoriaEquipamento categoria) throws NegocioException {
        exigirAdministrador();
        List<Equipamento> resultado = new ArrayList<>();
        for (Equipamento equipamento : dados.getEquipamentos()) {
            if (equipamento.isDisponivelParaDoacao()
                    && (categoria == null || equipamento.getCategoria() == categoria)) {
                resultado.add(equipamento);
            }
        }
        return resultado;
    }

    public Doacao registrarDoacao(int instituicaoId, List<Integer> equipamentosIds) throws NegocioException {
        Administrador admin = exigirAdministrador();
        InstituicaoBeneficiada instituicao = buscarInstituicao(instituicaoId);
        Doacao doacao = new Doacao(dados.gerarId(), admin, instituicao);
        for (Integer id : equipamentosIds) doacao.adicionarEquipamento(buscarEquipamento(id));
        doacao.executar();
        dados.getOperacoes().add(doacao);
        salvar();
        return doacao;
    }

    // ---------------------------------------------------------------------
    // Relatorios e historico - RF16 a RF18
    // ---------------------------------------------------------------------

    public List<Peca> pecasComEstoqueBaixo() throws NegocioException {
        exigirSenhaAlterada();
        List<Peca> resultado = new ArrayList<>();
        for (Peca peca : dados.getPecas()) if (peca.estaAbaixoDoMinimo()) resultado.add(peca);
        resultado.sort(Comparator.comparingInt(p -> p.getQuantidade() - p.getEstoqueMinimo()));
        return resultado;
    }

    public List<InstituicaoBeneficiada> relatorioDoacoesPorInstituicao() throws NegocioException {
        exigirAdministrador();
        List<InstituicaoBeneficiada> resultado = new ArrayList<>(dados.getInstituicoes());
        resultado.sort(Comparator.comparingInt(InstituicaoBeneficiada::getTotalEquipamentosRecebidos).reversed());
        return resultado;
    }

    public List<Operacao> historico(String tipo, Integer equipamentoId) throws NegocioException {
        exigirSenhaAlterada();
        Equipamento equipamento = equipamentoId == null ? null : buscarEquipamento(equipamentoId);
        List<Operacao> resultado = new ArrayList<>();
        for (Operacao operacao : dados.getOperacoes()) {
            boolean tipoCorreto = tipo == null || tipo.equals("Todas")
                    || (tipo.equals("Recuperacao") && operacao instanceof Recuperacao)
                    || (tipo.equals("Descarte") && operacao instanceof Descarte)
                    || (tipo.equals("Doacao") && operacao instanceof Doacao);
            if (tipoCorreto && (equipamento == null || operacao.envolve(equipamento))) resultado.add(operacao);
        }
        resultado.sort(Comparator.comparing(Operacao::getDataHora).thenComparingInt(Operacao::getId));
        return resultado;
    }
}
