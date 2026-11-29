package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Doacao de um ou mais equipamentos disponiveis para uma instituicao ativa. */
public class Doacao extends Operacao {
    private static final long serialVersionUID = 1L;
    private final Administrador administrador;
    private final InstituicaoBeneficiada instituicao;
    private final List<Equipamento> equipamentos = new ArrayList<>();

    public Doacao(int id, Administrador administrador, InstituicaoBeneficiada instituicao)
            throws DadosInvalidosException {
        super(id);
        if (administrador == null || instituicao == null) {
            throw new DadosInvalidosException("Administrador e instituicao sao obrigatorios.");
        }
        this.administrador = administrador;
        this.instituicao = instituicao;
    }

    Doacao(int id, java.time.LocalDateTime dataHora, Administrador administrador,
           InstituicaoBeneficiada instituicao, List<Equipamento> equipamentos) throws DadosInvalidosException {
        super(id, dataHora);
        if (administrador == null || instituicao == null) {
            throw new DadosInvalidosException("Administrador e instituicao sao obrigatorios.");
        }
        this.administrador = administrador;
        this.instituicao = instituicao;
        this.equipamentos.addAll(equipamentos);
        restaurarRegistrada();
    }

    void restaurarVinculos() {
        for (Equipamento equipamento : equipamentos) equipamento.restaurarDoacao(this);
        instituicao.adicionarDoacao(this);
        administrador.adicionarDoacao(this);
    }

    public void adicionarEquipamento(Equipamento equipamento) throws NegocioException {
        if (isRegistrada()) throw new OperacaoNaoPermitidaException("A doacao ja foi registrada.");
        if (equipamento == null) throw new DadosInvalidosException("O equipamento e obrigatorio.");
        if (equipamentos.contains(equipamento)) {
            throw new EquipamentoJaDoadoException("O mesmo equipamento nao pode aparecer duas vezes na doacao.");
        }
        equipamentos.add(equipamento);
    }

    @Override
    protected void validar() throws NegocioException {
        if (!administrador.isAtivo()) throw new AcessoNegadoException("Administrador inativo nao pode doar.");
        if (!instituicao.podeReceberDoacao()) {
            throw new InstituicaoInativaException("A instituicao esta inativa e nao pode receber doacoes.");
        }
        if (equipamentos.isEmpty()) throw new DadosInvalidosException("A doacao precisa ter ao menos um equipamento.");
        for (Equipamento equipamento : equipamentos) {
            if (equipamento.getDoacao() != null || equipamento.getEstado() == EstadoEquipamento.DOADO) {
                throw new EquipamentoJaDoadoException("O equipamento #" + equipamento.getId() + " ja foi doado.");
            }
            if (!equipamento.isDisponivelParaDoacao()) {
                throw new EquipamentoIndisponivelException("O equipamento #" + equipamento.getId()
                        + " nao esta disponivel para doacao.");
            }
        }
    }

    @Override
    protected void efetivar() throws NegocioException {
        for (Equipamento equipamento : equipamentos) equipamento.marcarDoado(this);
        instituicao.adicionarDoacao(this);
        administrador.adicionarDoacao(this);
    }

    @Override public Usuario getResponsavel() { return administrador; }
    @Override public boolean envolve(Equipamento equipamento) { return equipamentos.contains(equipamento); }
    @Override public String getTipoOperacao() { return "Doacao"; }
    @Override public String getResumo() {
        return equipamentos.size() + " equipamento(s) para '" + instituicao.getNome() + "'";
    }
    public int getQuantidadeEquipamentos() { return equipamentos.size(); }
    public Administrador getAdministrador() { return administrador; }
    public InstituicaoBeneficiada getInstituicao() { return instituicao; }
    public List<Equipamento> getEquipamentos() { return Collections.unmodifiableList(equipamentos); }
}
