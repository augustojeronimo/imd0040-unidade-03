package br.ufrn.imd.reuso;

/* Enumeracoes usadas pelo dominio. Ficaram juntas para evitar arquivos pequenos demais. */
enum CategoriaEquipamento {
    COMPUTADOR("Computador"), NOTEBOOK("Notebook"), MONITOR("Monitor"),
    IMPRESSORA("Impressora"), OUTRO("Outro");

    private final String descricao;
    CategoriaEquipamento(String descricao) { this.descricao = descricao; }
    @Override public String toString() { return descricao; }
}

enum TipoPeca {
    MEMORIA("Memoria"), ARMAZENAMENTO("Armazenamento"), FONTE("Fonte"),
    PLACA("Placa"), PROCESSADOR("Processador"), PERIFERICO("Periferico"), OUTRO("Outro");

    private final String descricao;
    TipoPeca(String descricao) { this.descricao = descricao; }
    @Override public String toString() { return descricao; }
}

enum EstadoEquipamento {
    CADASTRADO("Cadastrado"), EM_RECUPERACAO("Em recuperacao"),
    DISPONIVEL("Disponivel"), DESCARTADO("Descartado"), DOADO("Doado");

    private final String descricao;
    EstadoEquipamento(String descricao) { this.descricao = descricao; }

    // RN05: esta tabela e a unica que define as mudancas de estado permitidas.
    boolean podeIrPara(EstadoEquipamento destino) {
        switch (this) {
            case CADASTRADO:
                return destino == EM_RECUPERACAO;
            case EM_RECUPERACAO:
                return destino == CADASTRADO || destino == DISPONIVEL || destino == DESCARTADO;
            case DISPONIVEL:
                return destino == DOADO;
            default:
                return false; // DESCARTADO e DOADO sao estados finais.
        }
    }

    boolean isFinal() { return this == DESCARTADO || this == DOADO; }
    @Override public String toString() { return descricao; }
}

enum EstadoRecuperacao {
    EM_ANDAMENTO("Em andamento"), CONCLUIDA_COM_SUCESSO("Concluida com sucesso"),
    CONCLUIDA_SEM_SUCESSO("Concluida sem sucesso"), CANCELADA("Cancelada");

    private final String descricao;
    EstadoRecuperacao(String descricao) { this.descricao = descricao; }
    boolean podeIrPara(EstadoRecuperacao destino) {
        return this == EM_ANDAMENTO && destino != EM_ANDAMENTO;
    }
    @Override public String toString() { return descricao; }
}
