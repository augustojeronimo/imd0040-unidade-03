package br.ufrn.imd.reuso;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/* Interface de terminal. Esta classe pergunta, chama Sistema e mostra os resultados. */
public class Menu {
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final Sistema sistema;
    private final Scanner entrada = new Scanner(System.in);

    public Menu(Sistema sistema) { this.sistema = sistema; }

    public void executar() {
        while (true) {
            titulo("SISTEMA DE RECUPERACAO E DOACAO DE MATERIAIS ELETRONICOS");
            System.out.println("1 - Entrar");
            System.out.println("0 - Sair");
            int opcao = lerInteiro("Opcao");
            if (opcao == 0) return;
            if (opcao != 1) {
                erro("Opcao invalida.");
                continue;
            }
            entrar();
        }
    }

    private void entrar() {
        String login = lerTexto("Login");
        String senha = lerTexto("Senha");
        try {
            Usuario usuario = sistema.login(login, senha);
            sucesso("Bem-vindo(a), " + usuario.getNome() + " (" + usuario.getPerfil() + ").");
            if (usuario.isDeveAlterarSenha() && !trocarSenhaObrigatoria(senha)) {
                sistema.logout();
                return;
            }
            if (usuario instanceof Administrador) menuAdministrador();
            else menuTecnico();
        } catch (NegocioException erro) {
            erro(erro.getMessage());
        } finally {
            sistema.logout();
        }
    }

    private boolean trocarSenhaObrigatoria(String senhaAtual) {
        aviso("Primeiro acesso: voce precisa definir uma nova senha para continuar.");
        while (true) {
            String nova = lerTexto("Nova senha (vazio para sair)");
            if (nova.isEmpty()) return false;
            String confirmacao = lerTexto("Confirme a nova senha");
            if (!nova.equals(confirmacao)) {
                erro("A confirmacao nao confere.");
                continue;
            }
            try {
                sistema.alterarMinhaSenha(senhaAtual, nova);
                sucesso("Senha alterada.");
                return true;
            } catch (NegocioException erro) {
                erro(erro.getMessage());
            }
        }
    }

    // -----------------------------------------------------------------
    // Menu de administrador
    // -----------------------------------------------------------------

    private void menuAdministrador() {
        while (true) {
            titulo("MENU DO ADMINISTRADOR");
            System.out.println("1 - Gerenciar tecnicos");
            System.out.println("2 - Gerenciar instituicoes");
            System.out.println("3 - Consultar equipamentos disponiveis para doacao");
            System.out.println("4 - Registrar doacao");
            System.out.println("5 - Relatorio de doacoes por instituicao");
            System.out.println("6 - Relatorio de pecas com estoque baixo");
            System.out.println("7 - Historico de operacoes");
            System.out.println("8 - Alterar minha senha");
            System.out.println("0 - Sair da conta");
            switch (lerInteiro("Opcao")) {
                case 1: menuTecnicos(); break;
                case 2: menuInstituicoes(); break;
                case 3: executar(this::consultarDisponiveis); break;
                case 4: executar(this::registrarDoacao); break;
                case 5: executar(this::relatorioDoacoes); break;
                case 6: executar(this::relatorioEstoqueBaixo); break;
                case 7: executar(this::historico); break;
                case 8: executar(this::alterarSenha); break;
                case 0: return;
                default: erro("Opcao invalida.");
            }
        }
    }

    private void menuTecnicos() {
        while (true) {
            titulo("GERENCIAR TECNICOS");
            System.out.println("1 - Listar tecnicos");
            System.out.println("2 - Cadastrar tecnico");
            System.out.println("3 - Editar tecnico");
            System.out.println("4 - Inativar tecnico");
            System.out.println("5 - Reativar tecnico");
            System.out.println("6 - Remover tecnico");
            System.out.println("0 - Voltar");
            switch (lerInteiro("Opcao")) {
                case 1: executar(this::listarTecnicos); break;
                case 2: executar(this::cadastrarTecnico); break;
                case 3: executar(this::editarTecnico); break;
                case 4: executar(this::inativarTecnico); break;
                case 5: executar(this::reativarTecnico); break;
                case 6: executar(this::removerTecnico); break;
                case 0: return;
                default: erro("Opcao invalida.");
            }
        }
    }

    private void listarTecnicos() throws NegocioException {
        List<Tecnico> tecnicos = sistema.listarTecnicos();
        if (tecnicos.isEmpty()) info("Nenhum tecnico cadastrado.");
        for (Tecnico t : tecnicos) {
            System.out.printf("#%d | %s | login: %s | matricula: %s | especialidade: %s | limite: %d | %s%n",
                    t.getId(), t.getNome(), t.getLogin(), t.getMatricula(), t.getEspecialidade(),
                    t.getLimiteRecuperacoesSimultaneas(), t.isAtivo() ? "Ativo" : "Inativo");
        }
    }

    private void cadastrarTecnico() throws NegocioException {
        titulo("CADASTRAR TECNICO");
        Tecnico t = sistema.cadastrarTecnico(lerTexto("Nome"), lerTexto("Login"), lerTexto("Senha inicial"),
                lerTexto("Matricula"), lerTexto("Especialidade"), lerInteiro("Limite de recuperacoes simultaneas"));
        sucesso("Tecnico #" + t.getId() + " cadastrado. A senha sera trocada no primeiro acesso.");
    }

    private void editarTecnico() throws NegocioException {
        listarTecnicos();
        Tecnico t = sistema.buscarTecnico(lerInteiro("Id do tecnico"));
        sistema.editarTecnico(t.getId(), lerTextoAtual("Nome", t.getNome()),
                lerTextoAtual("Especialidade", t.getEspecialidade()),
                lerInteiroAtual("Limite de recuperacoes", t.getLimiteRecuperacoesSimultaneas()));
        sucesso("Tecnico atualizado.");
    }

    private void inativarTecnico() throws NegocioException {
        listarTecnicos();
        sistema.inativarTecnico(lerInteiro("Id do tecnico"));
        sucesso("Tecnico inativado.");
    }

    private void reativarTecnico() throws NegocioException {
        listarTecnicos();
        sistema.reativarTecnico(lerInteiro("Id do tecnico"));
        sucesso("Tecnico reativado.");
    }

    private void removerTecnico() throws NegocioException {
        listarTecnicos();
        int id = lerInteiro("Id do tecnico");
        if (confirmar("Remover o tecnico #" + id + "?")) {
            sistema.removerTecnico(id);
            sucesso("Tecnico removido.");
        }
    }

    private void menuInstituicoes() {
        while (true) {
            titulo("GERENCIAR INSTITUICOES");
            System.out.println("1 - Listar instituicoes");
            System.out.println("2 - Cadastrar instituicao");
            System.out.println("3 - Editar instituicao");
            System.out.println("4 - Inativar instituicao");
            System.out.println("5 - Reativar instituicao");
            System.out.println("6 - Remover instituicao");
            System.out.println("0 - Voltar");
            switch (lerInteiro("Opcao")) {
                case 1: executar(this::listarInstituicoes); break;
                case 2: executar(this::cadastrarInstituicao); break;
                case 3: executar(this::editarInstituicao); break;
                case 4: executar(this::inativarInstituicao); break;
                case 5: executar(this::reativarInstituicao); break;
                case 6: executar(this::removerInstituicao); break;
                case 0: return;
                default: erro("Opcao invalida.");
            }
        }
    }

    private void listarInstituicoes() throws NegocioException {
        List<InstituicaoBeneficiada> instituicoes = sistema.listarInstituicoes();
        if (instituicoes.isEmpty()) info("Nenhuma instituicao cadastrada.");
        for (InstituicaoBeneficiada i : instituicoes) {
            System.out.printf("#%d | %s | CNPJ: %s | %s | recebidos: %d | %s%n", i.getId(), i.getNome(),
                    i.getCnpjFormatado(), i.getContato(), i.getTotalEquipamentosRecebidos(),
                    i.isAtiva() ? "Ativa" : "Inativa");
        }
    }

    private void cadastrarInstituicao() throws NegocioException {
        InstituicaoBeneficiada i = sistema.cadastrarInstituicao(lerTexto("Nome"), lerTexto("CNPJ"),
                lerTexto("Endereco"), lerTexto("Contato"));
        sucesso("Instituicao #" + i.getId() + " cadastrada.");
    }

    private void editarInstituicao() throws NegocioException {
        listarInstituicoes();
        InstituicaoBeneficiada i = sistema.buscarInstituicao(lerInteiro("Id da instituicao"));
        sistema.editarInstituicao(i.getId(), lerTextoAtual("Nome", i.getNome()),
                lerTextoAtual("CNPJ", i.getCnpj()), lerTextoAtual("Endereco", i.getEndereco()),
                lerTextoAtual("Contato", i.getContato()));
        sucesso("Instituicao atualizada.");
    }

    private void inativarInstituicao() throws NegocioException {
        listarInstituicoes();
        sistema.inativarInstituicao(lerInteiro("Id da instituicao"));
        sucesso("Instituicao inativada.");
    }

    private void reativarInstituicao() throws NegocioException {
        listarInstituicoes();
        sistema.reativarInstituicao(lerInteiro("Id da instituicao"));
        sucesso("Instituicao reativada.");
    }

    private void removerInstituicao() throws NegocioException {
        listarInstituicoes();
        int id = lerInteiro("Id da instituicao");
        if (confirmar("Remover a instituicao #" + id + "?")) {
            sistema.removerInstituicao(id);
            sucesso("Instituicao removida.");
        }
    }

    private void consultarDisponiveis() throws NegocioException {
        titulo("EQUIPAMENTOS DISPONIVEIS PARA DOACAO");
        CategoriaEquipamento categoria = escolherCategoriaOpcional();
        List<Equipamento> equipamentos = sistema.equipamentosDisponiveis(categoria);
        if (equipamentos.isEmpty()) info("Nenhum equipamento disponivel para esse filtro.");
        for (Equipamento e : equipamentos) mostrarEquipamento(e);
    }

    private void registrarDoacao() throws NegocioException {
        titulo("REGISTRAR DOACAO");
        listarInstituicoes();
        int instituicaoId = lerInteiro("Id da instituicao que recebera a doacao");
        List<Equipamento> disponiveis = sistema.equipamentosDisponiveis(null);
        if (disponiveis.isEmpty()) {
            info("Nao ha equipamentos disponiveis para doacao.");
            return;
        }
        disponiveis.forEach(this::mostrarEquipamento);
        List<Integer> ids = new ArrayList<>();
        info("Informe os ids dos equipamentos. Deixe vazio para finalizar.");
        while (true) {
            Integer id = lerInteiroOpcional("Id do equipamento");
            if (id == null) break;
            ids.add(id);
        }
        Doacao doacao = sistema.registrarDoacao(instituicaoId, ids);
        sucesso("Doacao #" + doacao.getId() + " registrada com " + doacao.getQuantidadeEquipamentos()
                + " equipamento(s).");
    }

    private void relatorioDoacoes() throws NegocioException {
        titulo("DOACOES POR INSTITUICAO");
        List<InstituicaoBeneficiada> instituicoes = sistema.relatorioDoacoesPorInstituicao();
        if (instituicoes.isEmpty()) info("Nenhuma instituicao cadastrada.");
        for (InstituicaoBeneficiada i : instituicoes) {
            System.out.println("\n" + i.getNome() + " - " + i.getTotalEquipamentosRecebidos() + " equipamento(s)");
            if (i.getDoacoes().isEmpty()) info("  Nenhuma doacao registrada.");
            for (Doacao d : i.getDoacoes()) {
                System.out.println("  Doacao #" + d.getId() + " em " + d.getDataHora().format(DATA_HORA)
                        + " - " + d.getQuantidadeEquipamentos() + " equipamento(s)");
            }
        }
    }

    // -----------------------------------------------------------------
    // Menu de tecnico
    // -----------------------------------------------------------------

    private void menuTecnico() {
        while (true) {
            titulo("MENU DO TECNICO");
            System.out.println("1 - Gerenciar materiais");
            System.out.println("2 - Registrar entrada de estoque");
            System.out.println("3 - Iniciar recuperacao");
            System.out.println("4 - Consultar minhas recuperacoes em andamento");
            System.out.println("5 - Cancelar recuperacao");
            System.out.println("6 - Concluir recuperacao com sucesso");
            System.out.println("7 - Concluir sem sucesso e registrar descarte");
            System.out.println("8 - Relatorio de pecas com estoque baixo");
            System.out.println("9 - Historico de operacoes");
            System.out.println("10 - Alterar minha senha");
            System.out.println("0 - Sair da conta");
            switch (lerInteiro("Opcao")) {
                case 1: menuMateriais(); break;
                case 2: executar(this::entradaEstoque); break;
                case 3: executar(this::iniciarRecuperacao); break;
                case 4: executar(this::listarMinhasRecuperacoes); break;
                case 5: executar(this::cancelarRecuperacao); break;
                case 6: executar(this::concluirComSucesso); break;
                case 7: executar(this::registrarDescarte); break;
                case 8: executar(this::relatorioEstoqueBaixo); break;
                case 9: executar(this::historico); break;
                case 10: executar(this::alterarSenha); break;
                case 0: return;
                default: erro("Opcao invalida.");
            }
        }
    }

    private void menuMateriais() {
        while (true) {
            titulo("GERENCIAR MATERIAIS");
            System.out.println("1 - Consultar materiais");
            System.out.println("2 - Cadastrar equipamento");
            System.out.println("3 - Cadastrar peca");
            System.out.println("4 - Editar equipamento");
            System.out.println("5 - Editar peca");
            System.out.println("6 - Remover material");
            System.out.println("7 - Detalhar material");
            System.out.println("0 - Voltar");
            switch (lerInteiro("Opcao")) {
                case 1: executar(this::listarMateriais); break;
                case 2: executar(this::cadastrarEquipamento); break;
                case 3: executar(this::cadastrarPeca); break;
                case 4: executar(this::editarEquipamento); break;
                case 5: executar(this::editarPeca); break;
                case 6: executar(this::removerMaterial); break;
                case 7: executar(this::detalharMaterial); break;
                case 0: return;
                default: erro("Opcao invalida.");
            }
        }
    }

    private void listarMateriais() throws NegocioException {
        List<Material> materiais = sistema.listarMateriais();
        if (materiais.isEmpty()) info("Nenhum material cadastrado.");
        for (Material material : materiais) {
            if (material instanceof Equipamento) mostrarEquipamento((Equipamento) material);
            else mostrarPeca((Peca) material);
        }
    }

    private void cadastrarEquipamento() throws NegocioException {
        titulo("CADASTRAR EQUIPAMENTO");
        Equipamento e = sistema.cadastrarEquipamento(lerTexto("Descricao"), lerTexto("Numero de serie"),
                lerTexto("Marca"), lerTexto("Modelo"), escolherCategoria());
        sucesso("Equipamento #" + e.getId() + " cadastrado.");
    }

    private void cadastrarPeca() throws NegocioException {
        titulo("CADASTRAR PECA");
        Peca p = sistema.cadastrarPeca(lerTexto("Descricao"), escolherTipoPeca(),
                lerInteiro("Quantidade inicial"), lerInteiro("Estoque minimo"));
        sucesso("Peca #" + p.getId() + " cadastrada.");
    }

    private void editarEquipamento() throws NegocioException {
        listarMateriais();
        int id = lerInteiro("Id do equipamento");
        Material material = sistema.buscarMaterial(id);
        if (!(material instanceof Equipamento)) throw new DadosInvalidosException("O id nao e de equipamento.");
        Equipamento e = (Equipamento) material;
        sistema.editarEquipamento(id, lerTextoAtual("Descricao", e.getDescricao()),
                lerTextoAtual("Marca", e.getMarca()), lerTextoAtual("Modelo", e.getModelo()),
                escolherCategoriaComAtual(e.getCategoria()));
        sucesso("Equipamento atualizado.");
    }

    private void editarPeca() throws NegocioException {
        listarMateriais();
        int id = lerInteiro("Id da peca");
        Material material = sistema.buscarMaterial(id);
        if (!(material instanceof Peca)) throw new DadosInvalidosException("O id nao e de peca.");
        Peca p = (Peca) material;
        if (p.possuiMovimentacoes()) aviso("Peca movimentada: descricao e tipo ficam bloqueados; estoque minimo pode mudar.");
        sistema.editarPeca(id, lerTextoAtual("Descricao", p.getDescricao()),
                escolherTipoPecaComAtual(p.getTipo()), lerInteiroAtual("Estoque minimo", p.getEstoqueMinimo()));
        sucesso("Peca atualizada.");
    }

    private void removerMaterial() throws NegocioException {
        listarMateriais();
        int id = lerInteiro("Id do material");
        if (confirmar("Remover o material #" + id + "?")) {
            sistema.removerMaterial(id);
            sucesso("Material removido.");
        }
    }

    private void detalharMaterial() throws NegocioException {
        Material material = sistema.buscarMaterial(lerInteiro("Id do material"));
        titulo(material.getTipoMaterial() + " #" + material.getId());
        System.out.println("Descricao: " + material.getDescricao());
        System.out.println("Cadastro: " + material.getDataCadastro());
        if (material instanceof Equipamento) {
            Equipamento e = (Equipamento) material;
            mostrarEquipamento(e);
            System.out.println("Recuperacoes registradas: " + e.getRecuperacoes().size());
            for (Recuperacao r : e.getRecuperacoes()) System.out.println("  " + r.getResumo());
            if (e.getDoacao() != null) {
                System.out.println("Doado para: " + e.getDoacao().getInstituicao().getNome());
            }
        } else {
            Peca p = (Peca) material;
            mostrarPeca(p);
            System.out.println("Utilizacoes: " + p.getUtilizacoes().size());
            System.out.println("Reaproveitamentos: " + p.getReaproveitamentos().size());
        }
    }

    private void entradaEstoque() throws NegocioException {
        titulo("ENTRADA DE ESTOQUE");
        for (Peca p : sistema.listarPecas()) mostrarPeca(p);
        sistema.registrarEntradaEstoque(lerInteiro("Id da peca"), lerInteiro("Quantidade recebida"));
        sucesso("Estoque atualizado.");
    }

    private void iniciarRecuperacao() throws NegocioException {
        titulo("INICIAR RECUPERACAO");
        for (Material m : sistema.listarMateriais()) {
            if (m instanceof Equipamento && ((Equipamento) m).getEstado() == EstadoEquipamento.CADASTRADO) {
                mostrarEquipamento((Equipamento) m);
            }
        }
        Recuperacao r = sistema.iniciarRecuperacao(lerInteiro("Id do equipamento"));
        sucesso("Recuperacao #" + r.getId() + " iniciada.");
    }

    private void listarMinhasRecuperacoes() throws NegocioException {
        List<Recuperacao> recuperacoes = sistema.minhasRecuperacoes();
        if (recuperacoes.isEmpty()) info("Voce nao tem recuperacoes em andamento.");
        for (Recuperacao r : recuperacoes) {
            System.out.println("#" + r.getId() + " | equipamento #" + r.getEquipamento().getId()
                    + " | " + r.getEquipamento().getDescricao() + " | " + r.getEstado());
        }
    }

    private void cancelarRecuperacao() throws NegocioException {
        listarMinhasRecuperacoes();
        int id = lerInteiro("Id da recuperacao");
        if (confirmar("Cancelar a recuperacao? O equipamento voltara para Cadastrado.")) {
            sistema.cancelarRecuperacao(id);
            sucesso("Recuperacao cancelada. Nenhuma peca foi consumida.");
        }
    }

    private void concluirComSucesso() throws NegocioException {
        listarMinhasRecuperacoes();
        int id = lerInteiro("Id da recuperacao");
        Map<Integer, Integer> consumo = lerPecasUtilizadas();
        List<Peca> abaixoDoMinimo = sistema.concluirComSucesso(id, consumo);
        sucesso("Recuperacao concluida. O equipamento esta disponivel para doacao.");
        for (Peca p : abaixoDoMinimo) {
            aviso("Estoque baixo: " + p.getDescricao() + " (" + p.getQuantidade()
                    + " unidade(s), minimo " + p.getEstoqueMinimo() + ").");
        }
    }

    private void registrarDescarte() throws NegocioException {
        listarMinhasRecuperacoes();
        int id = lerInteiro("Id da recuperacao");
        String motivo = lerTexto("Motivo do descarte");
        Map<Integer, Integer> consumo = lerPecasUtilizadas();
        List<Sistema.ItemReaproveitamento> reaproveitadas = lerPecasReaproveitadas();
        Descarte descarte = sistema.registrarDescarte(id, motivo, consumo, reaproveitadas);
        sucesso("Descarte #" + descarte.getId() + " registrado; equipamento descartado.");
        for (PecaReaproveitada item : descarte.getPecasReaproveitadas()) {
            System.out.println("  +" + item.getQuantidade() + " unidade(s) em " + item.getPeca().getDescricao());
        }
    }

    private Map<Integer, Integer> lerPecasUtilizadas() throws NegocioException {
        Map<Integer, Integer> itens = new LinkedHashMap<>();
        info("Pecas utilizadas (deixe o id vazio para terminar):");
        for (Peca p : sistema.listarPecas()) if (p.getQuantidade() > 0) mostrarPeca(p);
        while (true) {
            Integer id = lerInteiroOpcional("Id da peca");
            if (id == null) return itens;
            int quantidade = lerInteiro("Quantidade utilizada");
            itens.merge(id, quantidade, Integer::sum);
        }
    }

    private List<Sistema.ItemReaproveitamento> lerPecasReaproveitadas() throws NegocioException {
        List<Sistema.ItemReaproveitamento> itens = new ArrayList<>();
        info("Pecas que podem ser reaproveitadas (descricao vazia para terminar):");
        while (true) {
            String descricao = lerTexto("Descricao da peca");
            if (descricao.isEmpty()) return itens;
            TipoPeca tipo = escolherTipoPeca();
            int quantidade = lerInteiro("Quantidade reaproveitada");
            Peca existente = sistema.localizarPecaCorrespondente(descricao, tipo);
            if (existente != null) info("A quantidade sera somada a peca #" + existente.getId() + ".");
            else info("Uma nova peca sera cadastrada no estoque.");
            itens.add(new Sistema.ItemReaproveitamento(descricao, tipo, quantidade));
        }
    }

    // -----------------------------------------------------------------
    // Relatorios, historico e senha (funcoes compartilhadas)
    // -----------------------------------------------------------------

    private void relatorioEstoqueBaixo() throws NegocioException {
        titulo("PECAS COM ESTOQUE BAIXO");
        List<Peca> pecas = sistema.pecasComEstoqueBaixo();
        if (pecas.isEmpty()) info("Nenhuma peca esta no estoque minimo ou abaixo dele.");
        for (Peca p : pecas) mostrarPeca(p);
    }

    private void historico() throws NegocioException {
        titulo("HISTORICO DE OPERACOES");
        System.out.println("1 - Todas  2 - Recuperacoes  3 - Descartes  4 - Doacoes");
        int tipoOpcao = lerInteiro("Tipo de operacao");
        String tipo = tipoOpcao == 2 ? "Recuperacao" : tipoOpcao == 3 ? "Descarte"
                : tipoOpcao == 4 ? "Doacao" : "Todas";
        Integer equipamentoId = lerInteiroOpcional("Id do equipamento (vazio para todos)");
        List<Operacao> operacoes = sistema.historico(tipo, equipamentoId);
        if (operacoes.isEmpty()) info("Nenhuma operacao encontrada.");
        for (Operacao op : operacoes) {
            System.out.println("#" + op.getId() + " | " + op.getTipoOperacao() + " | "
                    + op.getDataHora().format(DATA_HORA) + " | responsavel: " + op.getResponsavel().getNome()
                    + " | " + op.getResumo());
        }
    }

    private void alterarSenha() throws NegocioException {
        String atual = lerTexto("Senha atual");
        String nova = lerTexto("Nova senha");
        String confirmacao = lerTexto("Confirme a nova senha");
        if (!nova.equals(confirmacao)) throw new DadosInvalidosException("A confirmacao nao confere.");
        sistema.alterarMinhaSenha(atual, nova);
        sucesso("Senha alterada.");
    }

    // -----------------------------------------------------------------
    // Entrada de dados e exibicao
    // -----------------------------------------------------------------

    private void mostrarEquipamento(Equipamento e) {
        System.out.printf("#%d | %s | %s %s | serie: %s | %s | categoria: %s%n", e.getId(),
                e.getDescricao(), e.getMarca(), e.getModelo(), e.getNumeroSerie(), e.getEstado(), e.getCategoria());
    }

    private void mostrarPeca(Peca p) {
        System.out.printf("#%d | %s | tipo: %s | quantidade: %d | minimo: %d%s%n", p.getId(),
                p.getDescricao(), p.getTipo(), p.getQuantidade(), p.getEstoqueMinimo(),
                p.estaAbaixoDoMinimo() ? " | ESTOQUE BAIXO" : "");
    }

    private CategoriaEquipamento escolherCategoria() {
        return escolherEnum("Categoria do equipamento", CategoriaEquipamento.values());
    }

    private CategoriaEquipamento escolherCategoriaOpcional() {
        return escolherEnumOpcional("Categoria (0 para todas)", CategoriaEquipamento.values());
    }

    private CategoriaEquipamento escolherCategoriaComAtual(CategoriaEquipamento atual) {
        return escolherEnumComAtual("Categoria", CategoriaEquipamento.values(), atual);
    }

    private TipoPeca escolherTipoPeca() { return escolherEnum("Tipo de peca", TipoPeca.values()); }
    private TipoPeca escolherTipoPecaComAtual(TipoPeca atual) {
        return escolherEnumComAtual("Tipo de peca", TipoPeca.values(), atual);
    }

    private <T extends Enum<T>> T escolherEnum(String titulo, T[] valores) {
        while (true) {
            System.out.println(titulo + ":");
            for (int i = 0; i < valores.length; i++) System.out.println((i + 1) + " - " + valores[i]);
            int opcao = lerInteiro("Opcao");
            if (opcao >= 1 && opcao <= valores.length) return valores[opcao - 1];
            erro("Opcao invalida.");
        }
    }

    private <T extends Enum<T>> T escolherEnumOpcional(String titulo, T[] valores) {
        while (true) {
            System.out.println(titulo + ":");
            for (int i = 0; i < valores.length; i++) System.out.println((i + 1) + " - " + valores[i]);
            int opcao = lerInteiro("Opcao");
            if (opcao == 0) return null;
            if (opcao >= 1 && opcao <= valores.length) return valores[opcao - 1];
            erro("Opcao invalida.");
        }
    }

    private <T extends Enum<T>> T escolherEnumComAtual(String titulo, T[] valores, T atual) {
        System.out.println("Valor atual: " + atual + " (0 para manter)");
        for (int i = 0; i < valores.length; i++) System.out.println((i + 1) + " - " + valores[i]);
        while (true) {
            int opcao = lerInteiro("Opcao");
            if (opcao == 0) return atual;
            if (opcao >= 1 && opcao <= valores.length) return valores[opcao - 1];
            erro("Opcao invalida.");
        }
    }

    private String lerTexto(String rotulo) {
        System.out.print(rotulo + ": ");
        if (!entrada.hasNextLine()) throw new FimDeEntradaException();
        return entrada.nextLine().trim();
    }

    private String lerTextoAtual(String rotulo, String atual) {
        String resposta = lerTexto(rotulo + " [" + atual + "]");
        return resposta.isEmpty() ? atual : resposta;
    }

    private int lerInteiro(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try { return Integer.parseInt(texto); }
            catch (NumberFormatException erro) { erro("Digite um numero inteiro."); }
        }
    }

    private int lerInteiroAtual(String rotulo, int atual) {
        String texto = lerTexto(rotulo + " [" + atual + "]");
        if (texto.isEmpty()) return atual;
        try { return Integer.parseInt(texto); }
        catch (NumberFormatException erro) {
            erro("Valor invalido; mantendo o valor atual.");
            return atual;
        }
    }

    private Integer lerInteiroOpcional(String rotulo) {
        String texto = lerTexto(rotulo);
        if (texto.isEmpty()) return null;
        try { return Integer.parseInt(texto); }
        catch (NumberFormatException erro) {
            erro("Digite um numero inteiro ou deixe vazio.");
            return lerInteiroOpcional(rotulo);
        }
    }

    private boolean confirmar(String pergunta) {
        return lerTexto(pergunta + " (s/n)").equalsIgnoreCase("s");
    }

    private void executar(Acao acao) {
        try { acao.executar(); }
        catch (NegocioException erro) { erro(erro.getMessage()); }
    }

    private void titulo(String texto) {
        System.out.println("\n============================================================");
        System.out.println(texto);
        System.out.println("============================================================");
    }
    private void sucesso(String texto) { System.out.println("[OK] " + texto); }
    private void aviso(String texto) { System.out.println("[AVISO] " + texto); }
    private void erro(String texto) { System.out.println("[ERRO] " + texto); }
    private void info(String texto) { System.out.println(texto); }

    @FunctionalInterface
    private interface Acao { void executar() throws NegocioException; }
}
