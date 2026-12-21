package com.mmdev.cosecha.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** La política climática tiene una única definición numérica en el enum. */
class ClimaTest {

    @Test
    void soleadoNoAdelantaLaCaidaYLaLluviaLoHaceEnSeiscientosMilisegundos() {
        assertEquals(0L, Clima.SOLEADO.reduccionCaidaMs());
        assertEquals(600L, Clima.LLUVIA.reduccionCaidaMs());
    }

    @Test
    void laConstantePublicaSeDerivaDelValorDeLluvia() {
        assertEquals(Clima.LLUVIA.reduccionCaidaMs(), Clima.REDUCCION_CAIDA_LLUVIA_MS);
    }
}
