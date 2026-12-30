package com.bank.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IbanValidatorTest {

    @Test
    void accepteLesIbanDeDemonstration() {
        assertTrue(IbanValidator.isValid("TN5108015000123456789012"));
        assertTrue(IbanValidator.isValid("TN7208015000987654321098"));
        assertTrue(IbanValidator.isValid("TN5910006035183598478831"));
        assertTrue(IbanValidator.isValid("TN9314001000555566667777"));
    }

    @Test
    void accepteLesEspacesEtMinuscules() {
        assertTrue(IbanValidator.isValid("tn59 1000 6035 1835 9847 8831"));
    }

    @Test
    void refuseUneCleErronee() {
        assertFalse(IbanValidator.isValid("TN5810006035183598478831"));
    }

    @Test
    void refuseLesFormatsInvalides() {
        assertFalse(IbanValidator.isValid(""));
        assertFalse(IbanValidator.isValid(null));
        assertFalse(IbanValidator.isValid("1234"));
        assertFalse(IbanValidator.isValid("TN59-1000-6035"));
    }

    @Test
    void genereDesIbanTunisiensValides() {
        for (int i = 0; i < 50; i++) {
            String iban = IbanValidator.generateTunisian();
            assertEquals(24, iban.length());
            assertTrue(IbanValidator.isValid(iban), iban);
        }
    }

    @Test
    void formateParGroupesDeQuatre() {
        assertEquals("TN59 1000 6035 1835 9847 8831", IbanValidator.format("TN5910006035183598478831"));
    }
}
