package br.com.jajoguei.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsuarioServiceTest {

    @Test
    public void deveAceitarEmailValido() {

        assertTrue(UsuarioService.emailValido("teste@exemplo.com"));

    }
}
