package li.nexus.nexus.util;

public class DocumentoValidator {
    public static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")
                || cpf.chars().distinct().count() == 1) {
            return false;
        }

        int primeiroDigito = calcularDigitoCpf(cpf.substring(0, 9), 10);
        int segundoDigito = calcularDigitoCpf(cpf.substring(0, 10), 11);

        return primeiroDigito == Character.getNumericValue(cpf.charAt(9))
                && segundoDigito == Character.getNumericValue(cpf.charAt(10));
    }

    private static int calcularDigitoCpf(String base, int pesoInicial) {
        int soma = 0;

        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * (pesoInicial - i);
        }

        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    public static boolean cnpjValido(String cnpj) {
        if (cnpj == null || !cnpj.matches("\\d{14}")
                || cnpj.chars().distinct().count() == 1) {
            return false;
        }

        int[] pesosPrimeiroDigito = { 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
        int[] pesosSegundoDigito = { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };

        int primeiroDigito = calcularDigitoCnpj(
                cnpj.substring(0, 12),
                pesosPrimeiroDigito);

        int segundoDigito = calcularDigitoCnpj(
                cnpj.substring(0, 13),
                pesosSegundoDigito);

        return primeiroDigito == Character.getNumericValue(cnpj.charAt(12))
                && segundoDigito == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int calcularDigitoCnpj(String base, int[] pesos) {
        int soma = 0;

        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * pesos[i];
        }

        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
