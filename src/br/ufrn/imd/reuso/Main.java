package br.ufrn.imd.reuso;

import java.nio.file.Path;

/* Ponto de entrada: carrega os dados, garante o administrador e abre o menu. */
public class Main {
    public static void main(String[] args) {
        Path pastaDados = Path.of(args.length > 0 ? args[0] : "dados").toAbsolutePath();
        Persistencia persistencia = new Persistencia(pastaDados);

        try {
            DadosSistema dados = persistencia.carregar();
            if (persistencia.getAvisoCarga() != null) {
                System.out.println("[AVISO] " + persistencia.getAvisoCarga());
            }
            Sistema sistema = new Sistema(dados, persistencia);
            if (sistema.criarAdministradorPadrao()) {
                System.out.println("Primeira execucao: login 'admin' e senha 'admin'.");
                System.out.println("A troca da senha sera obrigatoria no primeiro acesso.\n");
            }
            new Menu(sistema).executar();
        } catch (NegocioException erro) {
            System.out.println("[ERRO] " + erro.getMessage());
            System.exit(1);
        } catch (FimDeEntradaException erro) {
            System.out.println("\nEntrada encerrada. Ate logo!");
        }
    }
}
