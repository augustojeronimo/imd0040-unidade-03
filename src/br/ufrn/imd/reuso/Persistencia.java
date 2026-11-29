package br.ufrn.imd.reuso;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* Persiste os dados em arquivos de texto separados, com backup e reconstrução dos relacionamentos. */
class Persistencia {
    private static final String[] ARQUIVOS = {
        "usuarios", "instituicoes", "equipamentos", "pecas", "recuperacoes",
        "pecas_utilizadas", "descartes", "pecas_reaproveitadas", "doacoes",
        "doacao_equipamentos", "sequencias"
    };

    private final Path diretorio;
    private boolean restauradoDoBackup;
    private String avisoCarga;

    Persistencia(Path diretorio) {
        this.diretorio = diretorio;
    }

    DadosSistema carregar() throws PersistenciaException {
        try {
            Files.createDirectories(diretorio);
            boolean existePrincipal = existeAlgumArquivo("");
            boolean existeBackup = existeAlgumArquivo(".bak");
            if (!existePrincipal && !existeBackup) return new DadosSistema();

            String erroPrincipal;
            try {
                exigirConjuntoCompleto("");
                restauradoDoBackup = false;
                return carregarDe("");
            } catch (Exception erro) {
                erroPrincipal = mensagem(erro);
            }

            try {
                exigirConjuntoCompleto(".bak");
                DadosSistema dados = carregarDe(".bak");
                restauradoDoBackup = true;
                avisoCarga = "Os arquivos principais estavam inconsistentes (" + erroPrincipal
                        + "). Os dados foram recuperados do backup.";
                return dados;
            } catch (Exception erroBackup) {
                throw new PersistenciaException("Nao foi possivel carregar os arquivos principais ("
                        + erroPrincipal + ") nem o backup (" + mensagem(erroBackup) + ").", erroBackup);
            }
        } catch (PersistenciaException erro) {
            throw erro;
        } catch (Exception erro) {
            throw new PersistenciaException("Falha ao acessar a pasta de dados.", erro);
        }
    }

    String getAvisoCarga() { return avisoCarga; }

    private DadosSistema carregarDe(String sufixo) throws Exception {
        DadosSistema dados = new DadosSistema();
        Map<Integer, List<Integer>> equipamentosPorDoacao = new HashMap<>();
        Set<Integer> equipamentosJaDoados = new HashSet<>();

        // 1. Entidades sem dependencias.
        ler("usuarios", sufixo, c -> {
            String tipo = c.get(0);
            int id = inteiro(c.get(1));
            String nome = c.get(2);
            String login = c.get(3);
            String hash = c.get(4);
            boolean ativo = booleano(c.get(5));
            boolean trocarSenha = booleano(c.get(6));
            if ("ADMINISTRADOR".equals(tipo)) {
                if (c.size() != 8 && c.size() != 10) throw new IllegalArgumentException("registro de administrador invalido");
                dados.getUsuarios().add(new Administrador(id, nome, login, hash, ativo, trocarSenha, c.get(7)));
            } else if ("TECNICO".equals(tipo)) {
                exigirCampos(c, 10);
                dados.getUsuarios().add(new Tecnico(id, nome, login, hash, ativo, trocarSenha,
                        c.get(7), c.get(8), inteiro(c.get(9))));
            } else {
                throw new IllegalArgumentException("tipo de usuario desconhecido: " + tipo);
            }
        });

        ler("instituicoes", sufixo, c -> {
            exigirCampos(c, 6);
            dados.getInstituicoes().add(new InstituicaoBeneficiada(inteiro(c.get(0)), c.get(1), c.get(2),
                    c.get(3), c.get(4), booleano(c.get(5))));
        });

        ler("equipamentos", sufixo, c -> {
            exigirCampos(c, 8);
            dados.getMateriais().add(new Equipamento(inteiro(c.get(0)), c.get(1), LocalDate.parse(c.get(2)),
                    c.get(3), c.get(4), c.get(5), CategoriaEquipamento.valueOf(c.get(6)),
                    EstadoEquipamento.valueOf(c.get(7))));
        });

        ler("pecas", sufixo, c -> {
            exigirCampos(c, 6);
            dados.getMateriais().add(new Peca(inteiro(c.get(0)), c.get(1), LocalDate.parse(c.get(2)),
                    TipoPeca.valueOf(c.get(3)), inteiro(c.get(4)), inteiro(c.get(5))));
        });

        // 2. Recuperacoes e os vinculos entre tecnico e equipamento.
        ler("recuperacoes", sufixo, c -> {
            exigirCampos(c, 6);
            Tecnico tecnico = buscarTecnico(dados, inteiro(c.get(2)));
            Equipamento equipamento = buscarEquipamento(dados, inteiro(c.get(3)));
            LocalDateTime conclusao = c.get(5).isEmpty() ? null : LocalDateTime.parse(c.get(5));
            Recuperacao recuperacao = new Recuperacao(inteiro(c.get(0)), LocalDateTime.parse(c.get(1)),
                    tecnico, equipamento, EstadoRecuperacao.valueOf(c.get(4)), conclusao);
            recuperacao.restaurarVinculos();
            dados.getOperacoes().add(recuperacao);
        });

        // 3. Pecas utilizadas: recupera o historico sem debitar o estoque novamente.
        ler("pecas_utilizadas", sufixo, c -> {
            exigirCampos(c, 3);
            Recuperacao recuperacao = buscarRecuperacao(dados, inteiro(c.get(0)));
            Peca peca = buscarPeca(dados, inteiro(c.get(1)));
            recuperacao.restaurarPecaUtilizada(new PecaUtilizada(peca, inteiro(c.get(2))));
        });

        // 4. Descartes e pecas reaproveitadas.
        ler("descartes", sufixo, c -> {
            exigirCampos(c, 4);
            Recuperacao recuperacao = buscarRecuperacao(dados, inteiro(c.get(2)));
            dados.getOperacoes().add(new Descarte(inteiro(c.get(0)), LocalDateTime.parse(c.get(1)),
                    recuperacao, c.get(3)));
        });

        ler("pecas_reaproveitadas", sufixo, c -> {
            exigirCampos(c, 3);
            Descarte descarte = buscarDescarte(dados, inteiro(c.get(0)));
            Peca peca = buscarPeca(dados, inteiro(c.get(1)));
            descarte.restaurarPecaReaproveitada(new PecaReaproveitada(peca, inteiro(c.get(2))));
        });

        // 5. Primeiro le os vinculos de equipamentos; depois recria as doacoes.
        ler("doacao_equipamentos", sufixo, c -> {
            exigirCampos(c, 2);
            int doacaoId = inteiro(c.get(0));
            int equipamentoId = inteiro(c.get(1));
            buscarEquipamento(dados, equipamentoId);
            if (!equipamentosJaDoados.add(equipamentoId)) {
                throw new IllegalStateException("equipamento #" + equipamentoId + " aparece em mais de uma doacao");
            }
            equipamentosPorDoacao.computeIfAbsent(doacaoId, chave -> new ArrayList<>()).add(equipamentoId);
        });

        ler("doacoes", sufixo, c -> {
            exigirCampos(c, 4);
            int id = inteiro(c.get(0));
            Administrador administrador = buscarAdministrador(dados, inteiro(c.get(2)));
            InstituicaoBeneficiada instituicao = buscarInstituicao(dados, inteiro(c.get(3)));
            List<Equipamento> equipamentos = new ArrayList<>();
            for (Integer equipamentoId : equipamentosPorDoacao.getOrDefault(id, List.of())) {
                equipamentos.add(buscarEquipamento(dados, equipamentoId));
            }
            Doacao doacao = new Doacao(id, LocalDateTime.parse(c.get(1)), administrador, instituicao, equipamentos);
            doacao.restaurarVinculos();
            dados.getOperacoes().add(doacao);
        });

        // 6. Restaura o contador e o ajusta para nunca reutilizar um identificador.
        ler("sequencias", sufixo, c -> {
            exigirCampos(c, 2);
            // Versoes anteriores mantinham uma sequencia por grupo de entidade.
            // Como esta versao usa um unico contador, adota o maior proximo id salvo.
            dados.ajustarProximoId(inteiro(c.get(1)));
        });
        int maiorId = maiorId(dados);
        dados.ajustarProximoId(maiorId + 1);

        verificarConsistencia(dados);
        return dados;
    }

    void salvar(DadosSistema dados) throws PersistenciaException {
        Map<String, List<String>> conteudo = gerarConteudo(dados);
        try {
            Files.createDirectories(diretorio);

            // Todos os arquivos temporarios sao preparados antes de substituir os atuais.
            for (Map.Entry<String, List<String>> item : conteudo.entrySet()) {
                Files.write(arquivo(item.getKey(), ".tmp"), item.getValue(), StandardCharsets.UTF_8);
            }

            // Preserva a ultima versao completa antes da substituicao.
            if (!restauradoDoBackup) {
                for (String nome : ARQUIVOS) {
                    Path atual = arquivo(nome, "");
                    if (Files.exists(atual)) {
                        Files.copy(atual, arquivo(nome, ".bak"), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }

            for (String nome : ARQUIVOS) mover(arquivo(nome, ".tmp"), arquivo(nome, ""));
            restauradoDoBackup = false;
            avisoCarga = null;
        } catch (IOException erro) {
            for (String nome : ARQUIVOS) {
                try { Files.deleteIfExists(arquivo(nome, ".tmp")); } catch (IOException ignorado) { /* limpeza */ }
            }
            throw new PersistenciaException("Falha ao gravar os arquivos de dados.", erro);
        }
    }

    private Map<String, List<String>> gerarConteudo(DadosSistema dados) {
        Map<String, List<String>> arquivos = new LinkedHashMap<>();

        List<String> usuarios = cabecalho("tipo;id;nome;login;senhaHash;ativo;deveAlterarSenha;cargo/matricula;especialidade;limite");
        for (Usuario usuario : dados.getUsuarios()) {
            if (usuario instanceof Administrador) {
                Administrador admin = (Administrador) usuario;
                usuarios.add(codificar("ADMINISTRADOR", admin.getId(), admin.getNome(), admin.getLogin(),
                        admin.getSenhaHash(), admin.isAtivo(), admin.isDeveAlterarSenha(), admin.getCargo(), "", ""));
            } else if (usuario instanceof Tecnico) {
                Tecnico tecnico = (Tecnico) usuario;
                usuarios.add(codificar("TECNICO", tecnico.getId(), tecnico.getNome(), tecnico.getLogin(),
                        tecnico.getSenhaHash(), tecnico.isAtivo(), tecnico.isDeveAlterarSenha(),
                        tecnico.getMatricula(), tecnico.getEspecialidade(), tecnico.getLimiteRecuperacoesSimultaneas()));
            }
        }
        arquivos.put("usuarios", usuarios);

        List<String> instituicoes = cabecalho("id;nome;cnpj;endereco;contato;ativa");
        for (InstituicaoBeneficiada instituicao : dados.getInstituicoes()) {
            instituicoes.add(codificar(instituicao.getId(), instituicao.getNome(), instituicao.getCnpj(),
                    instituicao.getEndereco(), instituicao.getContato(), instituicao.isAtiva()));
        }
        arquivos.put("instituicoes", instituicoes);

        List<String> equipamentos = cabecalho("id;descricao;dataCadastro;numeroSerie;marca;modelo;categoria;estado");
        for (Equipamento equipamento : dados.getEquipamentos()) {
            equipamentos.add(codificar(equipamento.getId(), equipamento.getDescricao(), equipamento.getDataCadastro(),
                    equipamento.getNumeroSerie(), equipamento.getMarca(), equipamento.getModelo(),
                    equipamento.getCategoria().name(), equipamento.getEstado().name()));
        }
        arquivos.put("equipamentos", equipamentos);

        List<String> pecas = cabecalho("id;descricao;dataCadastro;tipo;quantidade;estoqueMinimo");
        for (Peca peca : dados.getPecas()) {
            pecas.add(codificar(peca.getId(), peca.getDescricao(), peca.getDataCadastro(), peca.getTipo().name(),
                    peca.getQuantidade(), peca.getEstoqueMinimo()));
        }
        arquivos.put("pecas", pecas);

        List<String> recuperacoes = cabecalho("id;dataHora;tecnicoId;equipamentoId;estado;dataConclusao");
        List<String> utilizadas = cabecalho("recuperacaoId;pecaId;quantidade");
        for (Recuperacao recuperacao : dados.getRecuperacoes()) {
            recuperacoes.add(codificar(recuperacao.getId(), recuperacao.getDataHora(),
                    recuperacao.getTecnico().getId(), recuperacao.getEquipamento().getId(),
                    recuperacao.getEstado().name(), recuperacao.getDataConclusao()));
            for (PecaUtilizada item : recuperacao.getPecasUtilizadas()) {
                utilizadas.add(codificar(recuperacao.getId(), item.getPeca().getId(), item.getQuantidade()));
            }
        }
        arquivos.put("recuperacoes", recuperacoes);
        arquivos.put("pecas_utilizadas", utilizadas);

        List<String> descartes = cabecalho("id;dataHora;recuperacaoId;motivo");
        List<String> reaproveitadas = cabecalho("descarteId;pecaId;quantidade");
        for (Operacao operacao : dados.getOperacoes()) {
            if (operacao instanceof Descarte) {
                Descarte descarte = (Descarte) operacao;
                descartes.add(codificar(descarte.getId(), descarte.getDataHora(),
                        descarte.getRecuperacao().getId(), descarte.getMotivo()));
                for (PecaReaproveitada item : descarte.getPecasReaproveitadas()) {
                    reaproveitadas.add(codificar(descarte.getId(), item.getPeca().getId(), item.getQuantidade()));
                }
            }
        }
        arquivos.put("descartes", descartes);
        arquivos.put("pecas_reaproveitadas", reaproveitadas);

        List<String> doacoes = cabecalho("id;dataHora;administradorId;instituicaoId");
        List<String> doacaoEquipamentos = cabecalho("doacaoId;equipamentoId");
        for (Doacao doacao : dados.getDoacoes()) {
            doacoes.add(codificar(doacao.getId(), doacao.getDataHora(), doacao.getAdministrador().getId(),
                    doacao.getInstituicao().getId()));
            for (Equipamento equipamento : doacao.getEquipamentos()) {
                doacaoEquipamentos.add(codificar(doacao.getId(), equipamento.getId()));
            }
        }
        arquivos.put("doacoes", doacoes);
        arquivos.put("doacao_equipamentos", doacaoEquipamentos);

        arquivos.put("sequencias", cabecalho("nome;proximoId"));
        arquivos.get("sequencias").add(codificar("geral", dados.getProximoId()));
        return arquivos;
    }

    private void verificarConsistencia(DadosSistema dados) throws PersistenciaException {
        for (Doacao doacao : dados.getDoacoes()) {
            if (doacao.getEquipamentos().isEmpty()) {
                throw new PersistenciaException("Doacao sem equipamento: #" + doacao.getId() + ".", null);
            }
            for (Equipamento equipamento : doacao.getEquipamentos()) {
                if (equipamento.getEstado() != EstadoEquipamento.DOADO || equipamento.getDoacao() != doacao) {
                    throw new PersistenciaException("Vinculo inconsistente entre doacao #" + doacao.getId()
                            + " e equipamento #" + equipamento.getId() + ".", null);
                }
            }
        }
        for (Equipamento equipamento : dados.getEquipamentos()) {
            boolean doado = equipamento.getEstado() == EstadoEquipamento.DOADO;
            if (doado && equipamento.getDoacao() == null) {
                throw new PersistenciaException("Equipamento #" + equipamento.getId()
                        + " esta marcado como DOADO, mas nao aparece em uma doacao.", null);
            }
            if (!doado && equipamento.getDoacao() != null) {
                throw new PersistenciaException("Equipamento #" + equipamento.getId()
                        + " aparece em uma doacao, mas seu estado nao e DOADO.", null);
            }
            long emAndamento = equipamento.getRecuperacoes().stream().filter(Recuperacao::isEmAndamento).count();
            long esperado = equipamento.getEstado() == EstadoEquipamento.EM_RECUPERACAO ? 1 : 0;
            if (emAndamento != esperado) {
                throw new PersistenciaException("O historico de recuperacoes do equipamento #"
                        + equipamento.getId() + " nao corresponde ao seu estado atual.", null);
            }
            if (equipamento.getEstado() == EstadoEquipamento.DESCARTADO
                    && equipamento.getRecuperacoes().stream().noneMatch(r -> r.getDescarte() != null)) {
                throw new PersistenciaException("Equipamento descartado sem registro de descarte: #"
                        + equipamento.getId() + ".", null);
            }
        }
        for (Recuperacao recuperacao : dados.getRecuperacoes()) {
            if (recuperacao.getEstado() == EstadoRecuperacao.CONCLUIDA_SEM_SUCESSO
                    && recuperacao.getDescarte() == null) {
                throw new PersistenciaException("Recuperacao sem sucesso sem registro de descarte: #"
                        + recuperacao.getId() + ".", null);
            }
        }
    }

    private void ler(String nome, String sufixo, ProcessadorLinha processador) throws Exception {
        Path caminho = arquivo(nome, sufixo);
        List<String> linhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                processador.processar(decodificar(linha));
            } catch (Exception erro) {
                throw new IOException(caminho.getFileName() + ", linha " + (i + 1) + ": " + mensagem(erro), erro);
            }
        }
    }

    @FunctionalInterface
    private interface ProcessadorLinha { void processar(List<String> campos) throws Exception; }

    private void exigirConjuntoCompleto(String sufixo) throws IOException {
        for (String nome : ARQUIVOS) {
            if (!Files.exists(arquivo(nome, sufixo))) {
                throw new IOException("arquivo ausente: " + arquivo(nome, sufixo).getFileName());
            }
        }
    }

    private boolean existeAlgumArquivo(String sufixo) {
        for (String nome : ARQUIVOS) if (Files.exists(arquivo(nome, sufixo))) return true;
        return false;
    }

    private Path arquivo(String nome, String sufixo) { return diretorio.resolve(nome + ".txt" + sufixo); }

    private static List<String> cabecalho(String colunas) {
        List<String> linhas = new ArrayList<>();
        linhas.add("# " + colunas);
        return linhas;
    }

    private static String codificar(Object... valores) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (i > 0) linha.append(';');
            String valor = valores[i] == null ? "" : valores[i].toString();
            for (int j = 0; j < valor.length(); j++) {
                char caractere = valor.charAt(j);
                if (caractere == ';' || caractere == '\\') linha.append('\\').append(caractere);
                else if (caractere == '\n') linha.append("\\n");
                else if (caractere != '\r') linha.append(caractere);
            }
        }
        return linha.toString();
    }

    private static List<String> decodificar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        for (int i = 0; i < linha.length(); i++) {
            char caractere = linha.charAt(i);
            if (caractere == '\\' && i + 1 < linha.length()) {
                char proximo = linha.charAt(++i);
                campo.append(proximo == 'n' ? '\n' : proximo);
            } else if (caractere == ';') {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(caractere);
            }
        }
        campos.add(campo.toString());
        return campos;
    }

    private static void exigirCampos(List<String> campos, int quantidade) {
        if (campos.size() != quantidade) {
            throw new IllegalArgumentException("esperados " + quantidade + " campos, encontrados " + campos.size());
        }
    }

    private static int inteiro(String valor) { return Integer.parseInt(valor.trim()); }

    private static boolean booleano(String valor) {
        if (!"true".equalsIgnoreCase(valor) && !"false".equalsIgnoreCase(valor)) {
            throw new IllegalArgumentException("valor booleano invalido: " + valor);
        }
        return Boolean.parseBoolean(valor);
    }

    private static String mensagem(Exception erro) {
        return erro.getMessage() == null ? erro.getClass().getSimpleName() : erro.getMessage();
    }

    private static int maiorId(DadosSistema dados) {
        int maior = 0;
        for (Usuario item : dados.getUsuarios()) maior = Math.max(maior, item.getId());
        for (InstituicaoBeneficiada item : dados.getInstituicoes()) maior = Math.max(maior, item.getId());
        for (Material item : dados.getMateriais()) maior = Math.max(maior, item.getId());
        for (Operacao item : dados.getOperacoes()) maior = Math.max(maior, item.getId());
        return maior;
    }

    private static Tecnico buscarTecnico(DadosSistema dados, int id) {
        for (Tecnico item : dados.getTecnicos()) if (item.getId() == id) return item;
        throw new IllegalArgumentException("tecnico nao encontrado: " + id);
    }
    private static Administrador buscarAdministrador(DadosSistema dados, int id) {
        for (Usuario item : dados.getUsuarios()) {
            if (item instanceof Administrador && item.getId() == id) return (Administrador) item;
        }
        throw new IllegalArgumentException("administrador nao encontrado: " + id);
    }
    private static InstituicaoBeneficiada buscarInstituicao(DadosSistema dados, int id) {
        for (InstituicaoBeneficiada item : dados.getInstituicoes()) if (item.getId() == id) return item;
        throw new IllegalArgumentException("instituicao nao encontrada: " + id);
    }
    private static Equipamento buscarEquipamento(DadosSistema dados, int id) {
        for (Equipamento item : dados.getEquipamentos()) if (item.getId() == id) return item;
        throw new IllegalArgumentException("equipamento nao encontrado: " + id);
    }
    private static Peca buscarPeca(DadosSistema dados, int id) {
        for (Peca item : dados.getPecas()) if (item.getId() == id) return item;
        throw new IllegalArgumentException("peca nao encontrada: " + id);
    }
    private static Recuperacao buscarRecuperacao(DadosSistema dados, int id) {
        for (Recuperacao item : dados.getRecuperacoes()) if (item.getId() == id) return item;
        throw new IllegalArgumentException("recuperacao nao encontrada: " + id);
    }
    private static Descarte buscarDescarte(DadosSistema dados, int id) {
        for (Operacao item : dados.getOperacoes()) {
            if (item instanceof Descarte && item.getId() == id) return (Descarte) item;
        }
        throw new IllegalArgumentException("descarte nao encontrado: " + id);
    }

    private static void mover(Path origem, Path destino) throws IOException {
        try {
            Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException erro) {
            Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
