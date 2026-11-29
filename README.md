# Sistema de Gerenciamento de Recuperacao e Doacao de Materiais Eletronicos

## Informacoes do grupo

| Nome | Matricula |
| --- | ---: |
| Augusto Jerônimo Oliveira Freire | 20250041386 |
| Elton Gustavo da Silva Freitas | 20250024590 |
| Moallysson Lauã Jacinto de Oliveira | 20250058839 |

**Repositorio:** https://github.com/augustojeronimo/imd0040-unidade-03

## Como executar

O projeto utiliza Java puro, sem bibliotecas externas. Recomenda-se Java 11 ou superior.

### Linux

No terminal, dentro da pasta do projeto:

```bash
chmod +x executar.sh
./executar.sh
```

Ou compile e execute manualmente:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/br/ufrn/imd/reuso/*.java
java -cp out br.ufrn.imd.reuso.Main
```

### Windows

No Prompt de Comando, dentro da pasta do projeto:

```bat
executar.bat
```

Ou compile e execute manualmente:

```bat
if not exist out mkdir out
javac -encoding UTF-8 -d out src\br\ufrn\imd\reuso\*.java
java -cp out br.ufrn.imd.reuso.Main
```

### Primeiro acesso

Na primeira execucao, o programa cria automaticamente o administrador:

- **Login:** `admin`
- **Senha inicial:** `admin`

A troca da senha e obrigatoria no primeiro acesso. Depois disso, o administrador pode cadastrar os tecnicos.

Os dados ficam em `dados/`, em arquivos de texto separados por tipo: `usuarios.txt`, `instituicoes.txt`, `equipamentos.txt`, `pecas.txt`, `recuperacoes.txt`, `pecas_utilizadas.txt`, `descartes.txt`, `pecas_reaproveitadas.txt`, `doacoes.txt`, `doacao_equipamentos.txt` e `sequencias.txt`. Os campos são separados por ponto e vírgula; o sistema trata caracteres especiais para que descrições e textos não quebrem os registros.

A estrutura é a mesma definida no escopo original, então os arquivos de dados dessa versão anterior podem ser aproveitados. Antes de testar, faça uma cópia da pasta `dados` por segurança. Para iniciar uma base vazia, feche o programa e apague essa pasta.

## Objetivo

A aplicacao controla equipamentos e pecas selecionados previamente na triagem externa. Tecnicos cadastram materiais, controlam o estoque e realizam recuperacoes. Administradores gerenciam tecnicos e instituicoes e registram doacoes de equipamentos recuperados.

A triagem inicial, a coleta, o transporte, a reciclagem e o diagnostico tecnico detalhado nao fazem parte do sistema.

## Funcionalidades implementadas

O sistema preserva as 18 funcionalidades descritas em `escopo_e_requisitos.md`:

| ID | Funcionalidade | Perfil |
| --- | --- | --- |
| RF01 | Login e autenticacao | Ambos |
| RF02 | Alterar a propria senha | Ambos |
| RF03 | Cadastrar, consultar, editar, inativar, reativar e remover tecnicos | Administrador |
| RF04 | Cadastrar, consultar, editar, inativar, reativar e remover instituicoes | Administrador |
| RF05 | Cadastrar equipamentos | Tecnico |
| RF06 | Cadastrar pecas | Tecnico |
| RF07 | Consultar, editar e remover materiais | Tecnico |
| RF08 | Registrar entrada de estoque | Tecnico |
| RF09 | Iniciar recuperacao | Tecnico |
| RF10 | Cancelar recuperacao | Tecnico |
| RF11 | Concluir recuperacao com sucesso e informar pecas utilizadas | Tecnico |
| RF12 | Concluir sem sucesso, registrar descarte e pecas reaproveitaveis | Tecnico |
| RF13 | Inativar e reativar instituicoes | Administrador |
| RF14 | Registrar doacao de equipamentos | Administrador |
| RF15 | Consultar equipamentos disponiveis, com filtro por categoria | Administrador |
| RF16 | Relatorio de pecas com estoque baixo | Ambos |
| RF17 | Relatorio de doacoes por instituicao | Administrador |
| RF18 | Consultar historico por tipo de operacao e equipamento | Ambos |

## Regras de negocio principais

A implementacao mantem as 22 regras RN01-RN22 detalhadas em `escopo_e_requisitos.md`. As mais importantes para demonstrar o funcionamento sao:

1. **Permissoes:** tecnicos gerenciam materiais e recuperacoes; administradores gerenciam tecnicos, instituicoes e doacoes.
2. **Primeiro acesso:** o administrador inicial precisa trocar a senha antes de utilizar as outras funcoes.
3. **Estados:** equipamentos so podem seguir as transicoes permitidas; `DESCARTADO` e `DOADO` sao estados finais.
4. **Recuperacao:** so pode comecar para equipamento `CADASTRADO`, sem outra recuperacao em andamento, e respeitando o limite simultaneo do tecnico.
5. **Responsabilidade:** somente o tecnico que iniciou uma recuperacao pode conclui-la ou cancela-la.
6. **Cancelamento:** devolve o equipamento a `CADASTRADO` e nao altera o estoque.
7. **Consumo atomico:** todas as pecas sao validadas antes de qualquer debito. Se faltar uma, nenhuma quantidade e retirada.
8. **Descarte:** exige motivo, conclui a recuperacao sem sucesso e registra pecas reaproveitaveis.
9. **Consolidacao de estoque:** pecas reaproveitadas com descricao equivalente e mesmo tipo sao somadas ao registro existente.
10. **Doacao:** exige instituicao ativa e equipamento `DISPONIVEL`; cada equipamento so pode ser doado uma vez.
11. **Historico:** materiais ou usuarios com movimentacoes nao sao removidos quando isso apagaria referencias historicas.
12. **Inativacao:** instituicoes com doacoes e tecnicos com historico devem ser inativados em vez de removidos; tecnico com recuperacao em andamento nao pode ser inativado.

## Orientacao a objetos e classes

O projeto possui **13 classes de dominio**: 3 abstratas e 10 concretas. Portanto, atinge o minimo de 10 classes concretas descrito no PDF, sem contar enums, interface, servicos, persistencia ou menus.

| Classe | Papel |
| --- | --- |
| `Usuario` (abstrata) | Dados e regras comuns de autenticacao |
| `Administrador` | Perfil que gerencia usuarios, instituicoes e doacoes |
| `Tecnico` | Perfil que gerencia materiais e recuperacoes |
| `InstituicaoBeneficiada` | Instituicao que recebe equipamentos |
| `Material` (abstrata) | Dados comuns de equipamentos e pecas |
| `Equipamento` | Equipamento e suas transicoes de estado |
| `Peca` | Estoque, consumo e reaproveitamento |
| `Operacao` (abstrata) | Base das operacoes registradas no historico |
| `Recuperacao` | Processo de recuperacao de um equipamento |
| `Descarte` | Registro de recuperacao sem sucesso e reaproveitamento |
| `Doacao` | Doacao de equipamentos para uma instituicao |
| `PecaUtilizada` | Quantidade de peca consumida em uma recuperacao |
| `PecaReaproveitada` | Quantidade de peca recuperada em um descarte |

### Heranca e polimorfismo

**Situacao de polimorfismo 1 - `Material`:** o sistema chama `validarRemocao()` e `validarEdicao()` sem precisar decidir externamente qual material recebeu. `Equipamento` e `Peca` aplicam regras diferentes: por exemplo, equipamento descartado ou doado nao pode ser editado; peca movimentada nao pode ser removida.

**Situacao de polimorfismo 2 - `Operacao`:** `Recuperacao`, `Descarte` e `Doacao` implementam `validar()` e `efetivar()` com comportamentos diferentes. O metodo `executar()` da classe base chama esses metodos na ordem correta, e o historico trabalha com a classe comum `Operacao`.

Tambem ha heranca entre `Usuario`, `Administrador` e `Tecnico`, com atributos e comportamentos proprios para cada perfil.

## Estrutura simplificada do codigo

Todos os arquivos Java ficam em um unico pacote: `br.ufrn.imd.reuso`. Nao ha camadas de repositorios genericos, contextos de aplicacao nem varios servicos pequenos.

```text
src/br/ufrn/imd/reuso/
  Main.java                 Inicializacao do programa
  Menu.java                 Menus e entrada/saida pelo terminal
  Sistema.java              Funcionalidades, permissoes e regras de negocio
  DadosSistema.java         Listas de objetos mantidas em memoria
  Persistencia.java         Leitura e gravacao dos arquivos de texto
  Validacao.java            Validacoes e hash de senha
  Excecoes.java             Todas as excecoes personalizadas
  Enums.java                Estados, categorias e tipos
  Usuario.java              Classe base de usuarios
  Administrador.java        Perfil administrador
  Tecnico.java              Perfil tecnico
  Material.java              Classe base de materiais
  Equipamento.java          Equipamentos
  Peca.java                 Pecas e estoque
  InstituicaoBeneficiada.java
  Operacao.java             Classe base de operacoes
  Recuperacao.java          Recuperacoes
  Descarte.java             Descartes
  Doacao.java               Doacoes
  PecaUtilizada.java        Itens consumidos
  PecaReaproveitada.java    Itens reaproveitados
```

A ideia e separar o que o aluno precisa explicar em quatro partes: **entidades** (objetos do dominio), **Sistema** (regras e permissoes), **Menu** (interacao com o usuario) e **Persistencia** (salvar e carregar os dados).

## Persistencia

O sistema salva registros em arquivos de texto separados por tipo. Os relacionamentos são gravados por identificador e reconstruídos na inicialização: primeiro são carregados usuários, instituições, equipamentos e peças; depois são ligadas recuperações, peças utilizadas, descartes, reaproveitamentos e doações.

A cada gravação, `Persistencia` prepara os arquivos `.tmp`, copia os arquivos atuais para `.bak` e só então substitui os arquivos principais. Se a carga encontrar dados ausentes ou inconsistentes, tenta recuperar o conjunto de backups. O contador de identificadores fica em `sequencias.txt` e é ajustado para ficar acima do maior ID encontrado.

## Situacoes de risco

### 1. Estoque parcialmente debitado em uma recuperacao

- **Situacao:** o tecnico informa varias pecas para concluir uma recuperacao. As primeiras tem estoque, mas uma das ultimas nao possui quantidade suficiente. A mesma peca tambem pode ser informada em mais de uma linha.
- **Problema:** debitar item por item poderia reduzir o estoque antes de descobrir que a ultima quantidade e invalida.
- **Impacto:** os dados ficariam inconsistentes e o equipamento continuaria em recuperacao mesmo com pecas retiradas.
- **Mitigacao:** `Recuperacao.validarConsumo()` soma as quantidades por peca e confere todo o estoque antes de `registrarConclusao()` fazer qualquer debito. Se faltar uma peca, o estoque permanece igual.
- **Classes:** `Recuperacao`, `PecaUtilizada`, `Peca`.

### 2. Identificadores repetidos depois de reiniciar o programa

- **Situacao:** a aplicacao e fechada depois de cadastrar varios equipamentos e, em seguida, e iniciada novamente.
- **Problema:** um contador mantido somente na memoria poderia voltar ao valor inicial e atribuir um id ja utilizado.
- **Impacto:** operacoes poderiam apontar para o equipamento errado, comprometendo relacionamentos e historico.
- **Mitigacao:** `Persistencia` grava o próximo identificador em `sequencias.txt`. Na inicialização, compara o valor salvo com o maior ID encontrado nos registros e ajusta o contador para evitar reutilização.
- **Classes:** `DadosSistema`, `Persistencia`, `Material`, `Operacao`.

### 3. Programa encerrado durante a gravacao

- **Situacao:** a aplicacao e encerrada ou ocorre uma falha de energia enquanto uma doacao esta sendo salva.
- **Problema:** se o arquivo fosse sobrescrito diretamente, uma interrupcao poderia deixar dados incompletos.
- **Impacto:** o estado do equipamento, a doacao e o historico poderiam ficar divergentes.
- **Mitigacao:** `Persistencia` grava cada tabela em um arquivo `.tmp`, preserva a versão anterior em arquivos `.bak` e só depois substitui os arquivos principais. Na inicialização, tenta recuperar o conjunto de backups se encontrar arquivos ausentes ou inconsistentes.
- **Classes:** `Persistencia`, `DadosSistema`, `Doacao`, `Equipamento`.

### 4. Pecas reaproveitadas duplicadas no estoque

- **Situacao:** o tecnico registra no descarte uma peca chamada "Memoria RAM", mas ja existe no estoque uma peca "Memoria   RAM" do mesmo tipo.
- **Problema:** criar um segundo registro dividiria a quantidade de um mesmo item em dois lugares.
- **Impacto:** uma recuperacao poderia ser recusada por falta de estoque, embora a soma das pecas equivalentes fosse suficiente.
- **Mitigacao:** `Sistema` procura uma peca por descricao normalizada (ignorando acentos, maiusculas/minusculas e espacos repetidos) e tipo. Quando encontra, `Descarte` soma a quantidade no mesmo objeto `Peca`.
- **Classes:** `Sistema`, `Descarte`, `PecaReaproveitada`, `Peca`.

### 5. Tecnico inativado com recuperacao em andamento

- **Situacao:** um administrador tenta inativar um tecnico que ainda tem um equipamento em recuperacao.
- **Problema:** somente o tecnico responsavel pode concluir ou cancelar a recuperacao, mas um usuario inativo nao consegue entrar no sistema.
- **Impacto:** o equipamento poderia ficar permanentemente no estado `EM_RECUPERACAO`.
- **Mitigacao:** `Tecnico.validarInativacao()` verifica se ha recuperacoes em andamento e impede a inativacao ate que todas sejam concluidas ou canceladas.
- **Classes:** `Tecnico`, `Recuperacao`, `Equipamento`.

## Regras de negocio identificadas e nao implementadas

As funcionalidades abaixo foram identificadas durante a modelagem, mas permanecem fora do escopo desta versao:

1. Doacoes acima de uma quantidade definida precisam de aprovacao de um segundo administrador.
2. Recuperacoes em andamento ha muitos dias devem ser sinalizadas como atrasadas.
3. Administrador pode transferir uma recuperacao para outro tecnico.
4. Equipamentos doados possuem garantia e podem retornar ao fluxo de recuperacao em caso de defeito.
5. Uma instituicao tem limite de equipamentos recebidos por periodo.
6. Pecas reaproveitadas sao rastreadas individualmente ate o equipamento de origem.
7. Equipamentos cadastrados ha muito tempo sem recuperacao precisam ser reavaliados.
8. A doacao depende de confirmacao de recebimento pela instituicao.
9. Login e bloqueado depois de varias tentativas de senha incorreta.
10. Senhas expiram depois de um periodo definido.
11. Tecnicos podem ter especialidades que limitam as categorias de equipamento que podem recuperar.

## Documentos

- [Escopo e requisitos](escopo_e_requisitos.md)
- [Diagrama de classes UML](diagrama_classes.md)
- [Enunciado da atividade (PDF)](requisitos_atividade.pdf)
