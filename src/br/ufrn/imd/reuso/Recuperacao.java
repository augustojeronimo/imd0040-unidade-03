package br.ufrn.imd.reuso;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* Processo de recuperacao de um equipamento, iniciado e acompanhado por um tecnico. */
public class Recuperacao extends Operacao {
    private static final long serialVersionUID = 1L;
    private final Tecnico tecnico;
    private final Equipamento equipamento;
    private EstadoRecuperacao estado = EstadoRecuperacao.EM_ANDAMENTO;
    private LocalDateTime dataConclusao;
    private final List<PecaUtilizada> pecasUtilizadas = new ArrayList<>();
    private Descarte descarte;

    public Recuperacao(int id, Tecnico tecnico, Equipamento equipamento) throws DadosInvalidosException {
        super(id);
        if (tecnico == null || equipamento == null) {
            throw new DadosInvalidosException("Tecnico e equipamento sao obrigatorios.");
        }
        this.tecnico = tecnico;
        this.equipamento = equipamento;
    }

    Recuperacao(int id, LocalDateTime dataHora, Tecnico tecnico, Equipamento equipamento,
                EstadoRecuperacao estado, LocalDateTime dataConclusao) throws DadosInvalidosException {
        super(id, dataHora);
        if (tecnico == null || equipamento == null || estado == null) {
            throw new DadosInvalidosException("Tecnico, equipamento e estado sao obrigatorios.");
        }
        this.tecnico = tecnico;
        this.equipamento = equipamento;
        this.estado = estado;
        this.dataConclusao = dataConclusao;
        restaurarRegistrada();
    }

    void restaurarVinculos() {
        tecnico.adicionarRecuperacao(this);
        equipamento.restaurarRecuperacao(this);
    }
    void restaurarPecaUtilizada(PecaUtilizada item) {
        item.vincular(this);
        pecasUtilizadas.add(item);
        item.getPeca().registrarUtilizacao(item);
    }

    @Override
    protected void validar() throws NegocioException {
        if (equipamento.getEstado() != EstadoEquipamento.CADASTRADO
                || equipamento.getRecuperacaoEmAndamento() != null) {
            throw new EquipamentoIndisponivelException(
                    "Somente um equipamento cadastrado e sem recuperacao ativa pode iniciar o processo.");
        }
        if (!tecnico.isAtivo()) throw new AcessoNegadoException("O tecnico esta inativo.");
        if (!tecnico.podeAssumirRecuperacao()) {
            throw new LimiteRecuperacoesExcedidoException(
                    "O tecnico atingiu o limite de recuperacoes simultaneas.");
        }
    }

    @Override
    protected void efetivar() throws NegocioException {
        equipamento.iniciarRecuperacao(this);
        tecnico.adicionarRecuperacao(this);
    }

    public void verificarResponsavel(Tecnico solicitante) throws AcessoNegadoException {
        if (solicitante == null || solicitante.getId() != tecnico.getId()) {
            throw new AcessoNegadoException("Somente o tecnico responsavel pode alterar esta recuperacao.");
        }
    }

    public void cancelar(Tecnico solicitante) throws NegocioException {
        verificarResponsavel(solicitante);
        verificarPodeConcluir(EstadoRecuperacao.CANCELADA);
        equipamento.cancelarRecuperacao();
        estado = EstadoRecuperacao.CANCELADA;
        dataConclusao = LocalDateTime.now();
    }

    public void concluirComSucesso(Tecnico solicitante, List<PecaUtilizada> pecas) throws NegocioException {
        verificarResponsavel(solicitante);
        verificarPodeConcluir(EstadoRecuperacao.CONCLUIDA_COM_SUCESSO);
        validarConsumo(pecas);
        registrarConclusao(pecas, EstadoRecuperacao.CONCLUIDA_COM_SUCESSO);
        equipamento.marcarDisponivel();
    }

    void verificarPodeConcluir(EstadoRecuperacao destino) throws TransicaoEstadoInvalidaException {
        if (!estado.podeIrPara(destino) || equipamento.getEstado() != EstadoEquipamento.EM_RECUPERACAO) {
            throw new TransicaoEstadoInvalidaException("A recuperacao ou o equipamento nao esta em andamento.");
        }
    }

    // RN11: primeiro soma e valida todas as quantidades; so depois faz qualquer debito no estoque.
    void validarConsumo(List<PecaUtilizada> itens) throws NegocioException {
        Map<Peca, Integer> totais = new LinkedHashMap<>();
        for (PecaUtilizada item : itens) {
            if (item.getRecuperacao() != null) {
                throw new DadosInvalidosException("Uma peca utilizada ja esta vinculada a outra recuperacao.");
            }
            totais.merge(item.getPeca(), item.getQuantidade(), Integer::sum);
        }
        for (Map.Entry<Peca, Integer> entrada : totais.entrySet()) {
            if (!entrada.getKey().possuiDisponivel(entrada.getValue())) {
                throw new EstoqueInsuficienteException("Estoque insuficiente para '"
                        + entrada.getKey().getDescricao() + "': solicitado " + entrada.getValue()
                        + ", disponivel " + entrada.getKey().getQuantidade()
                        + ". Nenhuma peca foi debitada.");
            }
        }
    }

    void registrarConclusao(List<PecaUtilizada> itens, EstadoRecuperacao novoEstado) throws NegocioException {
        // A validacao completa ja foi feita antes deste metodo.
        for (PecaUtilizada item : itens) {
            item.getPeca().consumir(item.getQuantidade());
            item.vincular(this);
            item.getPeca().registrarUtilizacao(item);
            pecasUtilizadas.add(item);
        }
        estado = novoEstado;
        dataConclusao = LocalDateTime.now();
    }

    void vincularDescarte(Descarte descarte) { this.descarte = descarte; }

    @Override public Usuario getResponsavel() { return tecnico; }
    @Override public boolean envolve(Equipamento outro) { return equipamento == outro; }
    @Override public String getTipoOperacao() { return "Recuperacao"; }
    @Override public String getResumo() {
        return "Equipamento #" + equipamento.getId() + " (" + equipamento.getDescricao() + ") - " + estado
                + " - " + pecasUtilizadas.size() + " item(ns) de peca utilizada(s)";
    }

    public boolean isEmAndamento() { return estado == EstadoRecuperacao.EM_ANDAMENTO; }
    public Tecnico getTecnico() { return tecnico; }
    public Equipamento getEquipamento() { return equipamento; }
    public EstadoRecuperacao getEstado() { return estado; }
    public LocalDateTime getDataConclusao() { return dataConclusao; }
    public List<PecaUtilizada> getPecasUtilizadas() { return Collections.unmodifiableList(pecasUtilizadas); }
    public Descarte getDescarte() { return descarte; }
}
