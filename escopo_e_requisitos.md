# Sistema de Gerenciamento de Recuperação e Doação de Materiais Eletrônicos

## 1. Apresentação

O sistema é destinado ao gerenciamento dos materiais eletrônicos selecionados para recuperação em um centro de recebimento de resíduos eletrônicos. Ele permite registrar equipamentos e peças selecionados após a triagem externa, controlar o estoque de peças, registrar processos de recuperação, registrar o descarte de equipamentos irrecuperáveis (com reaproveitamento de peças) e administrar doações de equipamentos recuperados para instituições beneficiadas.

O projeto será desenvolvido em Java, aplicando os conceitos de programação orientada a objetos, persistência em arquivos e interface interativa em terminal.

## 2. Objetivos

- Organizar os equipamentos e peças selecionados para recuperação.
- Controlar o estoque de peças consumidas e reaproveitadas.
- Registrar e acompanhar recuperações de equipamentos, do início à conclusão.
- Registrar descartes de equipamentos irrecuperáveis e as peças reaproveitadas deles.
- Administrar instituições beneficiadas e doações de equipamentos disponíveis.
- Manter histórico consultável de todas as operações (recuperações, descartes e doações).

## 3. Escopo do sistema

### 3.1 Premissas

- A triagem geral dos resíduos é feita **fora** do sistema. Tudo o que é cadastrado já foi selecionado para recuperação ou reaproveitamento; o sistema não tem como verificar isso e, portanto, não trata essa condição como regra de negócio.
- Na primeira execução (sem arquivos de dados), o sistema cria um **administrador padrão**, que deve trocar a senha no primeiro acesso (RN04).

### 3.2 Fluxo principal

1. O técnico cadastra equipamentos e peças selecionados na triagem externa.
2. O técnico inicia a recuperação de um equipamento `CADASTRADO`.
3. A recuperação pode ser **cancelada** (o equipamento volta a `CADASTRADO`) ou **concluída**:
   - **com sucesso**: as peças utilizadas são debitadas do estoque e o equipamento fica `DISPONIVEL`;
   - **sem sucesso**: as peças utilizadas são debitadas, um **descarte** é registrado com motivo, peças reaproveitáveis do equipamento entram no estoque e o equipamento fica `DESCARTADO`.
4. O administrador registra doações de equipamentos `DISPONIVEL` para instituições ativas; os equipamentos passam a `DOADO`.

### 3.3 Fora do escopo

Coleta geral de resíduos, triagem inicial, transporte, reciclagem e diagnósticos técnicos detalhados. Regras identificadas e não implementadas estão listadas no [README](README.md#regras-de-negócio-identificadas-e-não-implementadas).

## 4. Perfis e permissões

| Perfil | Pode | Não pode |
| --- | --- | --- |
| **Administrador** | Login e troca de senha; gerenciar técnicos; gerenciar, inativar e reativar instituições; consultar equipamentos disponíveis; registrar doações; emitir relatórios; consultar histórico. | Gerenciar materiais, estoque, recuperações ou descartes. |
| **Técnico** | Login e troca de senha; cadastrar, consultar, editar e remover materiais; registrar entrada de estoque; iniciar, cancelar e concluir recuperações; registrar descartes e peças reaproveitáveis; emitir relatório de estoque baixo; consultar histórico. | Gerenciar usuários, instituições ou doações. |

## 5. Requisitos funcionais (funcionalidades)

Tipo: **CRUD** = cadastro/consulta/alteração/remoção básicos; **Negócio** = funcionalidade além do CRUD que envolve regras de negócio e/ou interação entre classes; **Relatório** = consulta agregada além do CRUD.

| ID | Funcionalidade | Perfil | Tipo | Regras / classes envolvidas |
| --- | --- | --- | --- | --- |
| RF01 | Autenticação (login) | Ambos | Negócio | RN03, RN04 — `Usuario` |
| RF02 | Alteração da própria senha | Ambos | Negócio | RN04 — `Usuario` |
| RF03 | Gerenciamento de técnicos (cadastrar, consultar, editar, inativar, remover) | Admin | CRUD | RN02, RN22 — `Tecnico` |
| RF04 | Gerenciamento de instituições (cadastrar, consultar, editar, remover) | Admin | CRUD | RN02, RN21 — `InstituicaoBeneficiada` |
| RF05 | Cadastro de equipamentos | Técnico | CRUD | RN01, RN06 — `Equipamento` |
| RF06 | Cadastro de peças | Técnico | CRUD | RN01, RN14 — `Peca` |
| RF07 | Consulta, edição e remoção de materiais | Técnico | CRUD | RN19, RN20 — `Material`, `Equipamento`, `Peca` |
| RF08 | Entrada (reposição) de estoque de peça | Técnico | Negócio | RN20 — `Peca` |
| RF09 | Iniciar recuperação | Técnico | Negócio | RN05, RN07, RN08 — `Recuperacao`, `Equipamento`, `Tecnico` |
| RF10 | Cancelar recuperação | Técnico | Negócio | RN09, RN10 — `Recuperacao`, `Equipamento` |
| RF11 | Concluir recuperação com sucesso (informando peças utilizadas) | Técnico | Negócio | RN09, RN11, RN12, RN15 — `Recuperacao`, `PecaUtilizada`, `Peca`, `Equipamento` |
| RF12 | Concluir recuperação sem sucesso e registrar descarte (com peças reaproveitáveis) | Técnico | Negócio | RN09, RN11–RN14 — `Recuperacao`, `Descarte`, `PecaReaproveitada`, `Peca`, `Equipamento` |
| RF13 | Inativar / reativar instituição | Admin | Negócio | RN17, RN21 — `InstituicaoBeneficiada` |
| RF14 | Registrar doação | Admin | Negócio | RN16–RN18 — `Doacao`, `Administrador`, `InstituicaoBeneficiada`, `Equipamento` |
| RF15 | Consultar equipamentos disponíveis para doação (filtro por categoria) | Admin | Relatório | `Equipamento` |
| RF16 | Relatório de peças com estoque baixo | Ambos | Relatório | RN15 — `Peca` |
| RF17 | Relatório de doações por instituição | Admin | Relatório | `Doacao`, `InstituicaoBeneficiada` |
| RF18 | Histórico de operações (filtro por tipo e por equipamento) | Ambos | Relatório | `Operacao`, `Recuperacao`, `Descarte`, `Doacao` |

Total: **18 funcionalidades**, sendo **13 além do CRUD básico** (RF01, RF02, RF08–RF18).

## 6. Requisitos não funcionais

| ID | Requisito | Descrição |
| --- | --- | --- |
| RNF01 | Linguagem | Java. |
| RNF02 | Orientação a objetos | Encapsulamento de todas as entidades, herança, abstração e polimorfismo entre classes próprias. |
| RNF03 | Persistência | Dados salvos em arquivos locais após cada operação que altere dados e carregados ao iniciar (seção 13). |
| RNF04 | Autenticação e autorização | Login com senha armazenada como hash; dois perfis com permissões diferentes. |
| RNF05 | Tratamento de erros | Exceções personalizadas para regras de negócio e validação de dados (seção 12). |
| RNF06 | Interface | Interface interativa em terminal (menus por perfil). |

## 7. Regras de negócio

Tipos: **A** = autorização; **E** = estado/transição; **V** = validação de negócio; **I** = integridade/histórico; **D** = comportamento dinâmico.

| ID | Tipo | Regra | Onde é aplicada | Exceção |
| --- | --- | --- | --- | --- |
| RN01 | A | Somente técnicos podem gerenciar materiais, estoque, recuperações e descartes. | Camada de serviço (verificação de perfil) | `AcessoNegadoException` |
| RN02 | A | Somente administradores podem gerenciar técnicos e instituições e registrar doações. | Camada de serviço | `AcessoNegadoException` |
| RN03 | V | Usuário inativo não pode se autenticar. | `Usuario.autenticar()` | `CredenciaisInvalidasException` |
| RN04 | D | O administrador padrão criado na primeira execução deve trocar a senha no primeiro acesso; até lá, nenhuma outra operação é liberada. | `Usuario.deveAlterarSenha()` | `AcessoNegadoException` |
| RN05 | E | O estado de um equipamento só pode mudar conforme a tabela 8.1; `DESCARTADO` e `DOADO` são estados finais. | `Equipamento.alterarEstado()` | `TransicaoEstadoInvalidaException` |
| RN06 | V | O número de série de um equipamento é único no sistema. | Serviço de materiais | `DadosInvalidosException` |
| RN07 | E | Uma recuperação só pode ser iniciada para equipamento `CADASTRADO`; um equipamento tem no máximo uma recuperação em andamento. | `Recuperacao.validar()` | `EquipamentoIndisponivelException` |
| RN08 | D | Um técnico não pode ter mais recuperações em andamento do que o seu limite de recuperações simultâneas. | `Tecnico.podeAssumirRecuperacao()` | `LimiteRecuperacoesExcedidoException` |
| RN09 | A | Somente o técnico responsável pela recuperação pode concluí-la ou cancelá-la. | `Recuperacao.verificarResponsavel()` | `AcessoNegadoException` |
| RN10 | E | Cancelar uma recuperação devolve o equipamento a `CADASTRADO`; como as peças só são debitadas na conclusão, nenhum estoque é alterado. | `Recuperacao.cancelar()` | `TransicaoEstadoInvalidaException` |
| RN11 | V | O consumo de peças na conclusão é atômico: as quantidades da mesma peça são somadas, todas são validadas contra o estoque e só então debitadas. Se qualquer uma for insuficiente, nada é debitado e a conclusão é recusada. | `Recuperacao.concluir…()`, `Peca.consumir()` | `EstoqueInsuficienteException` |
| RN12 | E | Conclusão com sucesso leva o equipamento a `DISPONIVEL`; conclusão sem sucesso exige o registro de um descarte e leva o equipamento a `DESCARTADO`. | `Recuperacao`, `Descarte.efetivar()` | `TransicaoEstadoInvalidaException` |
| RN13 | V | Todo descarte deve informar o motivo. | `Descarte.validar()` | `DadosInvalidosException` |
| RN14 | D | Peças reaproveitadas são consolidadas: se já existir peça com a mesma descrição normalizada e o mesmo tipo, a quantidade é somada a ela; caso contrário, uma nova peça é criada. | `Descarte.efetivar()`, `Peca.correspondeA()` | — |
| RN15 | D | Peça com quantidade menor ou igual ao estoque mínimo é sinalizada no relatório de estoque baixo e em aviso ao concluir uma recuperação que a deixe nessa situação. | `Peca.estaAbaixoDoMinimo()` | — |
| RN16 | E | Somente equipamentos `DISPONIVEL` podem ser doados; um equipamento não pode aparecer duas vezes na mesma doação nem em mais de uma doação. | `Doacao.validar()` | `EquipamentoIndisponivelException`, `EquipamentoJaDoadoException` |
| RN17 | V | Uma doação exige instituição cadastrada e **ativa** e pelo menos um equipamento. | `Doacao.validar()`, `InstituicaoBeneficiada.podeReceberDoacao()` | `InstituicaoInativaException`, `DadosInvalidosException` |
| RN18 | E | Após a doação, todos os equipamentos incluídos passam a `DOADO`. | `Doacao.efetivar()` | — |
| RN19 | I | Equipamento só pode ser removido se estiver `CADASTRADO` e sem nenhuma recuperação registrada; peça só pode ser removida se nunca foi utilizada nem reaproveitada. | `Material.validarRemocao()` (polimórfico) | `RemocaoNaoPermitidaException` |
| RN20 | I | Equipamentos `DESCARTADO` ou `DOADO` não podem ser editados; a quantidade de uma peça não é editada diretamente, apenas por entrada de estoque, consumo ou reaproveitamento. | `Material.validarEdicao()` (polimórfico) | `OperacaoNaoPermitidaException` |
| RN21 | I | Instituição com doações registradas não pode ser removida, apenas inativada; instituição inativa não recebe doações. | `InstituicaoBeneficiada.validarRemocao()` | `RemocaoNaoPermitidaException` |
| RN22 | I | Técnico com recuperação em andamento não pode ser removido nem inativado; técnico com operações no histórico só pode ser inativado. | `Tecnico.validarInativacao()`, `Tecnico.validarRemocao()` | `RemocaoNaoPermitidaException` |

## 8. Estados

### 8.1 Estados do equipamento (`EstadoEquipamento`)

| Estado | Descrição |
| --- | --- |
| `CADASTRADO` | Registrado e não está em recuperação. |
| `EM_RECUPERACAO` | Possui uma recuperação em andamento. |
| `DISPONIVEL` | Recuperado e apto para doação. |
| `DESCARTADO` | Considerado irrecuperável (estado final). |
| `DOADO` | Incluído em uma doação (estado final). |

| Estado inicial | Estado final | Condição |
| --- | --- | --- |
| `CADASTRADO` | `EM_RECUPERACAO` | Técnico inicia a recuperação. |
| `EM_RECUPERACAO` | `CADASTRADO` | Técnico responsável cancela a recuperação. |
| `EM_RECUPERACAO` | `DISPONIVEL` | Recuperação concluída com sucesso. |
| `EM_RECUPERACAO` | `DESCARTADO` | Recuperação concluída sem sucesso e descarte registrado. |
| `DISPONIVEL` | `DOADO` | Equipamento incluído em doação registrada pelo administrador. |

Qualquer outra transição lança `TransicaoEstadoInvalidaException`. As transições permitidas ficam centralizadas no enum (`EstadoEquipamento.podeTransicionarPara()`) e são aplicadas por `Equipamento.alterarEstado()`, que é privado e chamado apenas pelos métodos de negócio (`iniciarRecuperacao()`, `cancelarRecuperacao()`, `marcarDisponivel()`, `descartar()`, `marcarDoado()`).

### 8.2 Estados da recuperação (`EstadoRecuperacao`)

| Estado inicial | Estado final | Condição |
| --- | --- | --- |
| `EM_ANDAMENTO` | `CONCLUIDA_COM_SUCESSO` | Conclusão com sucesso. |
| `EM_ANDAMENTO` | `CONCLUIDA_SEM_SUCESSO` | Conclusão sem sucesso (gera descarte). |
| `EM_ANDAMENTO` | `CANCELADA` | Cancelamento pelo técnico responsável. |

Os três estados finais não admitem novas transições.

Peças não possuem fluxo de estados; são controladas por quantidade em estoque.

## 9. Classes de domínio

| Classe | Tipo | Atributos próprios | Comportamentos próprios |
| --- | --- | --- | --- |
| `Usuario` | Abstrata | id, nome, login, senhaHash, ativo, deveAlterarSenha | `autenticar()`, `alterarSenha()`, `inativar()`, `reativar()` |
| `Administrador` | Concreta (herda `Usuario`) | cargo, doacoesRegistradas | `getDoacoesRegistradas()` |
| `Tecnico` | Concreta (herda `Usuario`) | matricula, especialidade, limiteRecuperacoesSimultaneas, recuperacoes | `podeAssumirRecuperacao()`, `getRecuperacoesEmAndamento()`, `validarInativacao()`, `validarRemocao()` |
| `InstituicaoBeneficiada` | Concreta | id, nome, cnpj, endereco, contato, ativa, doacoes | `podeReceberDoacao()`, `inativar()`, `reativar()`, `validarRemocao()` |
| `Material` | Abstrata | id, descricao, dataCadastro | `validarRemocao()` e `validarEdicao()` (abstratos) |
| `Equipamento` | Concreta (herda `Material`) | numeroSerie, marca, modelo, categoria, estado, recuperacoes, doacao | `iniciarRecuperacao()`, `cancelarRecuperacao()`, `marcarDisponivel()`, `descartar()`, `marcarDoado()`, `getRecuperacaoEmAndamento()` |
| `Peca` | Concreta (herda `Material`) | tipo, quantidade, estoqueMinimo, utilizacoes, reaproveitamentos | `adicionar()`, `consumir()`, `possuiDisponivel()`, `estaAbaixoDoMinimo()`, `correspondeA()` |
| `Operacao` | Abstrata | id, dataHora | `executar()` (método-modelo), `validar()` e `efetivar()` (abstratos), `getResponsavel()`, `envolve(Equipamento)` |
| `Recuperacao` | Concreta (herda `Operacao`) | tecnico, equipamento, estado, dataConclusao, pecasUtilizadas, descarte | `concluirComSucesso()`, `concluirSemSucesso()`, `cancelar()`, `verificarResponsavel()` |
| `Descarte` | Concreta (herda `Operacao`) | recuperacao, motivo, pecasReaproveitadas | `adicionarPecaReaproveitada()` |
| `Doacao` | Concreta (herda `Operacao`) | administrador, instituicao, equipamentos | `adicionarEquipamento()`, `getQuantidadeEquipamentos()` |
| `PecaUtilizada` | Concreta | recuperacao, peca, quantidade | Valida quantidade e debita a peça na conclusão. |
| `PecaReaproveitada` | Concreta | descarte, peca, quantidade | Registra a origem da entrada de estoque vinda de um descarte. |

**Total: 13 classes de domínio** (10 concretas + 3 abstratas). Mesmo sem contar as abstratas, o mínimo de 10 é atingido.

Decisões de modelagem:
- **`Estoque` foi removido** como classe de domínio: a quantidade pertence à `Peca` (o que também dá à `Peca` membros próprios, exigência da Observação 3), e as consultas sobre o conjunto de peças ficam no repositório/serviço (não contabilizados).
- **`ItemDoacao` foi removido**: não possuía dados próprios além do vínculo. A `Doacao` mantém a lista de equipamentos, e o `Equipamento` referencia no máximo uma `Doacao`.
- **`Descarte` foi adicionado**: sem ele não haveria onde registrar data, responsável, motivo e peças reaproveitadas, o que é necessário para o histórico de descartes.
- **`Operacao` foi adicionada** como abstração comum de `Recuperacao`, `Descarte` e `Doacao`, servindo ao histórico e ao polimorfismo (seção 11.2).

O diagrama de classes UML completo está em [diagrama_classes.md](diagrama_classes.md).

## 10. Relacionamentos e multiplicidades

| Relacionamento | Tipo | Multiplicidade | Descrição |
| --- | --- | --- | --- |
| `Usuario` ← `Administrador`, `Tecnico` | Herança | — | Perfis de usuário. |
| `Material` ← `Equipamento`, `Peca` | Herança | — | Tipos de material. |
| `Operacao` ← `Recuperacao`, `Descarte`, `Doacao` | Herança | — | Tipos de operação registradas no histórico. |
| `Tecnico` — `Recuperacao` | Associação | 1 — 0..\* | Um técnico realiza várias recuperações. |
| `Equipamento` — `Recuperacao` | Associação | 1 — 0..\* | Um equipamento pode ter várias recuperações (após cancelamentos), mas **no máximo uma em andamento** (RN07). |
| `Recuperacao` ◆— `PecaUtilizada` | Composição | 1 — 0..\* | Uma recuperação pode não usar nenhuma peça ou usar várias. |
| `Peca` — `PecaUtilizada` | Associação | 1 — 0..\* | Uma peça pode ser utilizada em várias recuperações. |
| `Recuperacao` — `Descarte` | Associação | 1 — 0..1 | Só uma recuperação sem sucesso gera descarte. |
| `Descarte` ◆— `PecaReaproveitada` | Composição | 1 — 0..\* | Um descarte pode gerar várias entradas de peças. |
| `Peca` — `PecaReaproveitada` | Associação | 1 — 0..\* | Uma peça pode receber reaproveitamentos de vários descartes. |
| `Administrador` — `Doacao` | Associação | 1 — 0..\* | Um administrador registra várias doações. |
| `InstituicaoBeneficiada` — `Doacao` | Associação | 1 — 0..\* | Uma instituição recebe várias doações. |
| `Doacao` — `Equipamento` | Associação | 0..1 — 1..\* | Uma doação contém um ou mais equipamentos; um equipamento está em no máximo uma doação. |

## 11. Polimorfismo

### 11.1 Materiais: regras de remoção e edição

`Material` declara os métodos abstratos `validarRemocao()` e `validarEdicao()`. Os dois tipos compartilham o fluxo de manutenção (o serviço chama o mesmo método para qualquer material), mas cada um aplica regras de negócio próprias (RN19 e RN20):

| Método | `Equipamento` | `Peca` |
| --- | --- | --- |
| `validarRemocao()` | Permitida apenas em `CADASTRADO` e sem nenhuma recuperação. | Permitida apenas se nunca foi utilizada nem reaproveitada. |
| `validarEdicao()` | Proibida em `DESCARTADO` e `DOADO`. | Permitida para descrição, tipo e estoque mínimo; a quantidade nunca é editada diretamente. |

### 11.2 Operações: validação e efetivação

`Operacao` define o método-modelo `executar()`, que chama `validar()` e depois `efetivar()` (ambos abstratos). O histórico (RF18) trata todas as operações como `Operacao`, usando `getResponsavel()` e `envolve(Equipamento)` de forma polimórfica.

| Método | `Recuperacao` | `Descarte` | `Doacao` |
| --- | --- | --- | --- |
| `validar()` | Equipamento `CADASTRADO`, sem recuperação em andamento; técnico ativo e dentro do limite (RN07, RN08). | Recuperação concluída sem sucesso; motivo informado; quantidades reaproveitadas positivas (RN12, RN13). | Instituição ativa; ao menos um equipamento; todos `DISPONIVEL` e sem repetição (RN16, RN17). |
| `efetivar()` | Equipamento → `EM_RECUPERACAO`; recuperação registrada no técnico e no equipamento. | Equipamento → `DESCARTADO`; peças reaproveitadas consolidadas no estoque (RN14). | Equipamentos → `DOADO`; doação vinculada ao administrador e à instituição (RN18). |
| `getResponsavel()` | Técnico responsável. | Técnico da recuperação. | Administrador. |
| `envolve(e)` | `equipamento == e` | `recuperacao.equipamento == e` | `equipamentos.contains(e)` |

### 11.3 Usuários

`Administrador` e `Tecnico` herdam de `Usuario` e possuem atributos e comportamentos próprios (seção 9). Essa herança não é contada como uma das situações de polimorfismo, já que a principal diferença entre os perfis é de permissão.

## 12. Exceções personalizadas

Todas herdam de `NegocioException` (checked, herda de `Exception`), o que obriga a camada de interface a tratá-las e exibir uma mensagem adequada.

| Exceção | Situação |
| --- | --- |
| `DadosInvalidosException` | Dados informados não atendem às validações (campos obrigatórios, quantidades não positivas, número de série repetido, motivo vazio). |
| `CredenciaisInvalidasException` | Login inexistente, senha incorreta ou usuário inativo. |
| `AcessoNegadoException` | Operação não permitida para o perfil, técnico que não é o responsável ou troca de senha obrigatória pendente. |
| `EntidadeNaoEncontradaException` | Usuário, instituição, material ou operação com o id informado não existe. |
| `TransicaoEstadoInvalidaException` | Mudança de estado de equipamento ou recuperação fora das tabelas da seção 8. |
| `EquipamentoIndisponivelException` | Equipamento em estado inadequado para iniciar recuperação ou ser doado. |
| `EquipamentoJaDoadoException` | Equipamento já doado ou repetido na mesma doação (subclasse de `EquipamentoIndisponivelException`). |
| `EstoqueInsuficienteException` | Quantidade solicitada de uma peça maior que a disponível. |
| `LimiteRecuperacoesExcedidoException` | Técnico atingiu o limite de recuperações simultâneas. |
| `InstituicaoInativaException` | Doação para instituição inativa. |
| `RemocaoNaoPermitidaException` | Remoção ou inativação que comprometeria o histórico ou deixaria operações órfãs. |
| `OperacaoNaoPermitidaException` | Edição de material em estado que não permite alteração. |
| `PersistenciaException` | Falha de leitura/gravação ou inconsistência detectada ao carregar os arquivos. |

## 13. Persistência de dados

- Arquivos de texto delimitados no diretório `dados/`, um por tipo: `usuarios`, `instituicoes`, `equipamentos`, `pecas`, `recuperacoes`, `pecas_utilizadas`, `descartes`, `pecas_reaproveitadas`, `doacoes`, `doacao_equipamentos` e `sequencias`.
- Relacionamentos são gravados por id e reconstruídos como referências entre objetos na carga.
- **Carga** na inicialização; se não houver arquivos, cria o administrador padrão (seção 3.1).
- **Gravação** após toda operação que altere dados, de forma segura: todos os arquivos são gravados primeiro como `.tmp`, os atuais viram `.bak` e só então os `.tmp` são renomeados.
- **Sequências de id** são persistidas e, na carga, ajustadas para `max(id) + 1`.
- **Verificação de consistência** na carga (ex.: equipamento presente em doação deve estar `DOADO`). Em caso de falha, o sistema tenta carregar os `.bak` e, se também falharem, lança `PersistenciaException`.

## 14. Classes auxiliares previstas (não contabilizadas)

- **Enums:** `EstadoEquipamento`, `EstadoRecuperacao`, `CategoriaEquipamento`, `TipoPeca`.
- **Serviços:** `AutenticacaoService`, `UsuarioService`, `InstituicaoService`, `MaterialService`, `RecuperacaoService`, `DoacaoService`, `RelatorioService`.
- **Persistência:** `GerenciadorPersistencia`, repositórios por entidade, `SequenciaId`.
- **Interface:** menus de terminal por perfil.
- **Exceções:** seção 12.

## 15. Situações de risco e regras não implementadas

Ambas estão documentadas no [README](README.md), conforme exigido pela atividade.

## 16. Tecnologias e ferramentas

| Tecnologia / ferramenta | Utilização |
| --- | --- |
| Java | Linguagem de desenvolvimento. |
| IntelliJ IDEA | Ambiente de desenvolvimento. |
| Terminal | Interface de interação com o sistema. |
| Arquivos locais | Persistência de dados. |
| Git / GitHub | Versionamento e colaboração. |
| Markdown / Mermaid | Documentação e diagrama de classes UML. |

## 17. Resumo e rastreabilidade com a atividade

| Requisito da atividade | Atendimento |
| --- | --- |
| 1. Mínimo 10 classes | 13 classes de domínio (seção 9) |
| a. Encapsulamento | Atributos privados; alteração de estado apenas por métodos de negócio |
| b. 2 situações de polimorfismo | `Material` (11.1) e `Operacao` (11.2) |
| c. ≥ 10 regras de negócio | 22 regras (seção 7) |
| d. Regras não implementadas no README | README |
| e. Operações com múltiplas classes | RF09–RF12, RF14, RF18 |
| f. Exceções personalizadas e validação | 13 exceções (seção 12) |
| g. Diagrama de classes UML | [diagrama_classes.md](diagrama_classes.md) |
| h. Persistência em arquivos | Seção 13 |
| i. Estado dinâmico com transições | `Equipamento` e `Recuperacao` (seção 8) |
| j. Autenticação e 2 perfis | Administrador e Técnico (seção 4) |
| k. 5 situações de risco | README |
| l. ≥ 15 funcionalidades, ≥ 7 além do CRUD | 18 funcionalidades, 13 além do CRUD (seção 5) |
