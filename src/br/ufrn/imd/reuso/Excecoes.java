package br.ufrn.imd.reuso;

/* Excecao-base: os erros de regra de negocio sao tratados na interface. */
class NegocioException extends Exception {
    NegocioException(String mensagem) { super(mensagem); }
}

class DadosInvalidosException extends NegocioException {
    DadosInvalidosException(String mensagem) { super(mensagem); }
}

class CredenciaisInvalidasException extends NegocioException {
    CredenciaisInvalidasException(String mensagem) { super(mensagem); }
}

class AcessoNegadoException extends NegocioException {
    AcessoNegadoException(String mensagem) { super(mensagem); }
}

class EntidadeNaoEncontradaException extends NegocioException {
    EntidadeNaoEncontradaException(String mensagem) { super(mensagem); }
}

class TransicaoEstadoInvalidaException extends NegocioException {
    TransicaoEstadoInvalidaException(String mensagem) { super(mensagem); }
}

class EquipamentoIndisponivelException extends NegocioException {
    EquipamentoIndisponivelException(String mensagem) { super(mensagem); }
}

class EquipamentoJaDoadoException extends EquipamentoIndisponivelException {
    EquipamentoJaDoadoException(String mensagem) { super(mensagem); }
}

class EstoqueInsuficienteException extends NegocioException {
    EstoqueInsuficienteException(String mensagem) { super(mensagem); }
}

class LimiteRecuperacoesExcedidoException extends NegocioException {
    LimiteRecuperacoesExcedidoException(String mensagem) { super(mensagem); }
}

class InstituicaoInativaException extends NegocioException {
    InstituicaoInativaException(String mensagem) { super(mensagem); }
}

class RemocaoNaoPermitidaException extends NegocioException {
    RemocaoNaoPermitidaException(String mensagem) { super(mensagem); }
}

class OperacaoNaoPermitidaException extends NegocioException {
    OperacaoNaoPermitidaException(String mensagem) { super(mensagem); }
}

class PersistenciaException extends NegocioException {
    PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem + (causa == null ? "" : " Detalhe: " + causa.getMessage()));
    }
}

class FimDeEntradaException extends RuntimeException {
    FimDeEntradaException() { super("Entrada encerrada."); }
}
