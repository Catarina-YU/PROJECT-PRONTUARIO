package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class UtilityClass {

    private UtilityClass() {
    	
    }

    public static boolean validarCPF(String cpf) {
        if (cpf == null) return false;

        cpf = cpf.replaceAll("\\D", "");

        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) return false;

        try {
            int soma1 = 0, soma2 = 0;
            for (int i = 0; i < 9; i++) {
                int digito = Character.getNumericValue(cpf.charAt(i));
                soma1 += digito * (10 - i);
                soma2 += digito * (11 - i);
            }
            int d1 = soma1 % 11;
            d1 = (d1 < 2) ? 0 : 11 - d1;
            soma2 += d1 * 2;
            int d2 = soma2 % 11;
            d2 = (d2 < 2) ? 0 : 11 - d2;

            return d1 == Character.getNumericValue(cpf.charAt(9)) &&
                   d2 == Character.getNumericValue(cpf.charAt(10));
        } catch (Exception e) {
            return false;
        }
    }

    public static String formatarCPF(String cpf) {
        cpf = cpf.replaceAll("\\D", "");
        if (cpf.length() != 11) return cpf;
        return cpf.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }


    public static boolean validarData(String data) {
        if (data == null || !data.matches("\\d{2}/\\d{2}/\\d{4}")) return false;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate.parse(data, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }


    public static LocalDate converterParaLocalDate(String data) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return LocalDate.parse(data, formatter);
    }


    public static String formatarData(LocalDate data) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return data.format(formatter);
    }


    public static boolean validarNome(String nome) {
        if (nome == null) return false;
        nome = nome.trim();
        if (nome.length() < 3 || nome.length() > 100) return false;
        return Pattern.matches("[\\p{L} ]+", nome);
    }
} 
