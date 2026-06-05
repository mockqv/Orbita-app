package orbita.ui;

import java.util.Scanner;

/** Utilitários de entrada/saída no terminal para a UI da Órbita. */
public class Console {

    private final Scanner scanner = new Scanner(System.in);

    public String texto(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Lê senha sem eco quando há console real; caso contrário, lê normal. */
    public String senha(String prompt) {
        java.io.Console c = System.console();
        if (c != null) {
            char[] ch = c.readPassword(prompt);
            return ch == null ? "" : new String(ch).trim();
        }
        return texto(prompt);
    }

    public int inteiro(String prompt) {
        while (true) {
            String entrada = texto(prompt);
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                erro("Digite um número válido.");
            }
        }
    }

    /** Lê inteiro no intervalo [min, max]. */
    public int inteiro(String prompt, int min, int max) {
        while (true) {
            int v = inteiro(prompt);
            if (v >= min && v <= max) {
                return v;
            }
            erro("Escolha entre " + min + " e " + max + ".");
        }
    }

    public boolean simNao(String prompt) {
        String r = texto(prompt + " (s/n): ").toLowerCase();
        return r.startsWith("s");
    }

    public void titulo(String t) {
        System.out.println();
        System.out.println("┌" + "─".repeat(Math.max(2, t.length() + 2)) + "┐");
        System.out.println("│ " + t + " │");
        System.out.println("└" + "─".repeat(Math.max(2, t.length() + 2)) + "┘");
    }

    public void secao(String t) {
        System.out.println();
        System.out.println("── " + t + " " + "─".repeat(Math.max(0, 40 - t.length())));
    }

    public void linha() {
        System.out.println("─".repeat(44));
    }

    public void print(String s) {
        System.out.println(s);
    }

    public void vazio() {
        System.out.println();
    }

    public void info(String s) {
        System.out.println("  " + s);
    }

    public void sucesso(String s) {
        System.out.println("✅ " + s);
    }

    public void aviso(String s) {
        System.out.println("⚠️  " + s);
    }

    public void erro(String s) {
        System.out.println("❌ " + s);
    }

    public void pausar() {
        texto("\n[Enter para continuar] ");
    }
}
