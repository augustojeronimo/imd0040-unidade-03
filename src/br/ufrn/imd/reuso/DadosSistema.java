package br.ufrn.imd.reuso;

import java.util.ArrayList;
import java.util.List;

/* Guarda os objetos do sistema em memoria. A classe inteira e salva no arquivo de dados. */
class DadosSistema implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<InstituicaoBeneficiada> instituicoes = new ArrayList<>();
    private final List<Material> materiais = new ArrayList<>();
    private final List<Operacao> operacoes = new ArrayList<>();
    private int proximoId = 1;

    int gerarId() { return proximoId++; }
    int getProximoId() { return proximoId; }
    void ajustarProximoId(int valor) { proximoId = Math.max(proximoId, valor); }
    List<Usuario> getUsuarios() { return usuarios; }
    List<InstituicaoBeneficiada> getInstituicoes() { return instituicoes; }
    List<Material> getMateriais() { return materiais; }
    List<Operacao> getOperacoes() { return operacoes; }

    List<Tecnico> getTecnicos() {
        List<Tecnico> resultado = new ArrayList<>();
        for (Usuario usuario : usuarios) if (usuario instanceof Tecnico) resultado.add((Tecnico) usuario);
        return resultado;
    }
    List<Equipamento> getEquipamentos() {
        List<Equipamento> resultado = new ArrayList<>();
        for (Material material : materiais) if (material instanceof Equipamento) resultado.add((Equipamento) material);
        return resultado;
    }
    List<Peca> getPecas() {
        List<Peca> resultado = new ArrayList<>();
        for (Material material : materiais) if (material instanceof Peca) resultado.add((Peca) material);
        return resultado;
    }
    List<Recuperacao> getRecuperacoes() {
        List<Recuperacao> resultado = new ArrayList<>();
        for (Operacao operacao : operacoes) if (operacao instanceof Recuperacao) resultado.add((Recuperacao) operacao);
        return resultado;
    }
    List<Doacao> getDoacoes() {
        List<Doacao> resultado = new ArrayList<>();
        for (Operacao operacao : operacoes) if (operacao instanceof Doacao) resultado.add((Doacao) operacao);
        return resultado;
    }
}
