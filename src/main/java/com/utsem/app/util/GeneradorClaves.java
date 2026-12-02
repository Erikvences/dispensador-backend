package com.utsem.app.util;

import java.security.SecureRandom;

public class GeneradorClaves {

    private static final SecureRandom random = new SecureRandom();

    // Genera un token para el QR
    public static String generarTokenQR() {

        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

        StringBuilder token = new StringBuilder("UTSEM-");

        for (int i = 0; i < 8; i++) {

            token.append(
                caracteres.charAt(
                    random.nextInt(caracteres.length())
                )
            );

        }

        return token.toString();

    }
    
    public static String generarClaveSesion(int numero){

        return String.format("SES%06d", numero);

    }

}