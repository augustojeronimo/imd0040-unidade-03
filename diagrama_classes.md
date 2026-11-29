# Diagrama de Classes UML

O diagrama foi atualizado para corresponder a esta versao simplificada do projeto. Todos os tipos do codigo estao no pacote `br.ufrn.imd.reuso`. As excecoes ficam juntas em `Excecoes.java` e os enums em `Enums.java`.

## 1. Classes de dominio

```mermaid
classDiagram
    direction TB

    class Identificavel {
        <<interface>>
        +getId() int
    }

    class Usuario {
        <<abstract>>
        -int id
        -String nome
        -String login
        -String senhaHash
        -boolean ativo
        -boolean deveAlterarSenha
        +autenticar(String senha) void
        +alterarSenha(String atual, String nova) void
        +inativar() void
        +reativar() void
        +getPerfil() String*
    }

    class Administrador {
        -String cargo
        -List~Doacao~ doacoes
        +getDoacoes() List
        +getPerfil() String
    }

    class Tecnico {
        -String matricula
        -String especialidade
        -int limiteRecuperacoesSimultaneas
        -List~Recuperacao~ recuperacoes
        +podeAssumirRecuperacao() boolean
        +getRecuperacoesEmAndamento() int
        +validarRemocao() void
        +validarInativacao() void
    }

    class InstituicaoBeneficiada {
        -int id
        -String nome
        -String cnpj
        -String endereco
        -String contato
        -boolean ativa
        -List~Doacao~ doacoes
        +podeReceberDoacao() boolean
        +inativar() void
        +reativar() void
        +validarRemocao() void
    }

    class Material {
        <<abstract>>
        -int id
        -String descricao
        -LocalDate dataCadastro
        +validarRemocao() void*
        +validarEdicao() void*
        +getTipoMaterial() String*
    }

    class Equipamento {
        -String numeroSerie
        -String marca
        -String modelo
        -CategoriaEquipamento categoria
        -EstadoEquipamento estado
        -List~Recuperacao~ recuperacoes
        -Doacao doacao
        +iniciarRecuperacao(Recuperacao) void
        +cancelarRecuperacao() void
        +marcarDisponivel() void
        +descartar() void
        +marcarDoado(Doacao) void
        +getRecuperacaoEmAndamento() Recuperacao
        +validarRemocao() void
        +validarEdicao() void
    }

    class Peca {
        -TipoPeca tipo
        -int quantidade
        -int estoqueMinimo
        -List~PecaUtilizada~ utilizacoes
        -List~PecaReaproveitada~ reaproveitamentos
        +adicionar(int quantidade) void
        +consumir(int quantidade) void
        +estaAbaixoDoMinimo() boolean
        +correspondeA(String, TipoPeca) boolean
        +validarRemocao() void
        +validarEdicao() void
    }

    class Operacao {
        <<abstract>>
        -int id
        -LocalDateTime dataHora
        -boolean registrada
        +executar() void
        +validar() void*
        +efetivar() void*
        +getResponsavel() Usuario*
        +envolve(Equipamento) boolean*
    }

    class Recuperacao {
        -Tecnico tecnico
        -Equipamento equipamento
        -EstadoRecuperacao estado
        -LocalDateTime dataConclusao
        -List~PecaUtilizada~ pecasUtilizadas
        -Descarte descarte
        +concluirComSucesso(Tecnico, List) void
        +cancelar(Tecnico) void
        +verificarResponsavel(Tecnico) void
        +validarConsumo(List) void
    }

    class Descarte {
        -Recuperacao recuperacao
        -String motivo
        -List~PecaUtilizada~ pecasUtilizadas
        -List~PecaReaproveitada~ pecasReaproveitadas
        +validar() void
        +efetivar() void
    }

    class Doacao {
        -Administrador administrador
        -InstituicaoBeneficiada instituicao
        -List~Equipamento~ equipamentos
        +adicionarEquipamento(Equipamento) void
        +validar() void
        +efetivar() void
    }

    class PecaUtilizada {
        -Recuperacao recuperacao
        -Peca peca
        -int quantidade
    }

    class PecaReaproveitada {
        -Descarte descarte
        -Peca peca
        -int quantidade
    }

    Usuario <|-- Administrador
    Usuario <|-- Tecnico
    Material <|-- Equipamento
    Material <|-- Peca
    Operacao <|-- Recuperacao
    Operacao <|-- Descarte
    Operacao <|-- Doacao
    Identificavel <|.. Usuario
    Identificavel <|.. InstituicaoBeneficiada
    Identificavel <|.. Material
    Identificavel <|.. Operacao

    Tecnico "1" --> "0..*" Recuperacao : realiza
    Equipamento "1" --> "0..*" Recuperacao : recebe
    Recuperacao "1" *-- "0..*" PecaUtilizada : registra
    Peca "1" --> "0..*" PecaUtilizada : consumida em
    Recuperacao "1" --> "0..1" Descarte : pode gerar
    Descarte "1" *-- "0..*" PecaReaproveitada : registra
    Peca "1" --> "0..*" PecaReaproveitada : recebe
    Administrador "1" --> "0..*" Doacao : registra
    InstituicaoBeneficiada "1" --> "0..*" Doacao : recebe
    Doacao "1" --> "1..*" Equipamento : contem

    Equipamento --> EstadoEquipamento
    Equipamento --> CategoriaEquipamento
    Recuperacao --> EstadoRecuperacao
    Peca --> TipoPeca
```

## 2. Classes de apoio e aplicacao

```mermaid
classDiagram
    direction LR

    class Main {
        +main(String[] args) void
    }
    class Menu {
        -Sistema sistema
        -Scanner entrada
        +executar() void
    }
    class Sistema {
        -DadosSistema dados
        -Persistencia persistencia
        -Usuario usuarioLogado
        +login(String, String) Usuario
        +alterarMinhaSenha(String, String) void
        +cadastrarTecnico(...) Tecnico
        +cadastrarInstituicao(...) InstituicaoBeneficiada
        +cadastrarEquipamento(...) Equipamento
        +cadastrarPeca(...) Peca
        +iniciarRecuperacao(int) Recuperacao
        +concluirComSucesso(...) List
        +registrarDescarte(...) Descarte
        +registrarDoacao(...) Doacao
        +historico(...) List
    }
    class DadosSistema {
        -List~Usuario~ usuarios
        -List~InstituicaoBeneficiada~ instituicoes
        -List~Material~ materiais
        -List~Operacao~ operacoes
        -int proximoId
        +gerarId() int
    }
    class Persistencia {
        -Path diretorio
        -boolean restauradoDoBackup
        +carregar() DadosSistema
        +salvar(DadosSistema) void
    }
    class Validacao {
        +texto(String, String) String
        +positivo(int, String) int
        +naoNegativo(int, String) int
        +normalizar(String) String
        +gerarHash(String) String
        +conferirSenha(String, String) boolean
    }
    class ItemReaproveitamento {
        -String descricao
        -TipoPeca tipo
        -int quantidade
    }
    class Acao {
        <<interface interna do Menu>>
        +executar() void
    }

    Main ..> Persistencia : carrega dados
    Main ..> Sistema : inicializa
    Main ..> Menu : abre
    Menu --> Sistema : chama funcionalidades
    Menu ..> Acao : executa acoes
    Sistema --> DadosSistema : consulta e altera
    Sistema --> Persistencia : salva
    Sistema ..> Validacao : valida entradas
    Sistema ..> ItemReaproveitamento : recebe dados do descarte
    Persistencia ..> DadosSistema : serializa
```

## 3. Enumeracoes

```mermaid
classDiagram
    class CategoriaEquipamento {
        <<enumeration>>
        COMPUTADOR
        NOTEBOOK
        MONITOR
        IMPRESSORA
        OUTRO
    }
    class TipoPeca {
        <<enumeration>>
        MEMORIA
        ARMAZENAMENTO
        FONTE
        PLACA
        PROCESSADOR
        PERIFERICO
        OUTRO
    }
    class EstadoEquipamento {
        <<enumeration>>
        CADASTRADO
        EM_RECUPERACAO
        DISPONIVEL
        DESCARTADO
        DOADO
        +podeIrPara(EstadoEquipamento) boolean
        +isFinal() boolean
    }
    class EstadoRecuperacao {
        <<enumeration>>
        EM_ANDAMENTO
        CONCLUIDA_COM_SUCESSO
        CONCLUIDA_SEM_SUCESSO
        CANCELADA
        +podeIrPara(EstadoRecuperacao) boolean
    }
```

## 4. Excecoes personalizadas

Todas as excecoes estao declaradas em `Excecoes.java`. Elas sao package-private porque o projeto usa um unico pacote; assim, todas as classes da aplicacao conseguem utiliza-las sem criar um arquivo para cada excecao.

```mermaid
classDiagram
    Exception <|-- NegocioException
    NegocioException <|-- DadosInvalidosException
    NegocioException <|-- CredenciaisInvalidasException
    NegocioException <|-- AcessoNegadoException
    NegocioException <|-- EntidadeNaoEncontradaException
    NegocioException <|-- TransicaoEstadoInvalidaException
    NegocioException <|-- EquipamentoIndisponivelException
    EquipamentoIndisponivelException <|-- EquipamentoJaDoadoException
    NegocioException <|-- EstoqueInsuficienteException
    NegocioException <|-- LimiteRecuperacoesExcedidoException
    NegocioException <|-- InstituicaoInativaException
    NegocioException <|-- RemocaoNaoPermitidaException
    NegocioException <|-- OperacaoNaoPermitidaException
    NegocioException <|-- PersistenciaException
    RuntimeException <|-- FimDeEntradaException
```

## 5. Observacoes de modelagem

- Os atributos das entidades sao privados e acessados por metodos publicos.
- `Material` e `Operacao` sao abstratas porque representam conceitos compartilhados por outras classes.
- `Material` implementa o primeiro exemplo de polimorfismo: `Equipamento` e `Peca` possuem validacoes proprias de edicao e remocao.
- `Operacao` implementa o segundo exemplo: `Recuperacao`, `Descarte` e `Doacao` validam e efetivam comportamentos diferentes por meio de `executar()`.
- O equipamento pode ter varias recuperacoes no historico, mas no maximo uma em andamento.
- Uma doacao possui um ou mais equipamentos; cada equipamento pode pertencer a no maximo uma doacao.
- A persistencia salva o grafo de objetos completo, preservando as referencias entre as classes.


## 3. Persistência em arquivos

A classe `Persistencia` concentra a leitura e a gravação das tabelas de texto previstas no escopo: `usuarios.txt`, `instituicoes.txt`, `equipamentos.txt`, `pecas.txt`, `recuperacoes.txt`, `pecas_utilizadas.txt`, `descartes.txt`, `pecas_reaproveitadas.txt`, `doacoes.txt`, `doacao_equipamentos.txt` e `sequencias.txt`. Os relacionamentos são salvos por ID e reconstruídos na carga. A gravação usa arquivos `.tmp` e cópias `.bak` para permitir recuperação quando um conjunto principal está incompleto ou inconsistente.
