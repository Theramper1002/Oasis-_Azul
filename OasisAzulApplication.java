package com.oasisazul;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OasisAzulApplication {

    public static void main(String[] args) {
        SpringApplication.run(OasisAzulApplication.class, args);

        System.out.println("""

                =========================================
                        OASIS AZUL - HOTELES
                =========================================

                Servidor iniciado correctamente.

                URL:
                http://localhost:8080

                =========================================
                """);
    }
}
