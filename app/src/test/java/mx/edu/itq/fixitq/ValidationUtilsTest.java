package mx.edu.itq.fixitq;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.util.ValidationUtils;

public class ValidationUtilsTest {

    @Test public void email_valido() {
        assertTrue(ValidationUtils.isValidEmail("alumno@queretaro.tecnm.mx"));
        assertTrue(ValidationUtils.isValidEmail("  user.name+tag@mail.com "));
    }

    @Test public void email_invalido() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("sin-arroba.com"));
        assertFalse(ValidationUtils.isValidEmail("a@b"));
    }

    @Test public void password_minimo_seis() {
        assertTrue(ValidationUtils.isValidPassword("123456"));
        assertFalse(ValidationUtils.isValidPassword("12345"));
        assertFalse(ValidationUtils.isValidPassword(null));
    }

    @Test public void nombre_minimo_tres() {
        assertTrue(ValidationUtils.isValidName("Ana"));
        assertFalse(ValidationUtils.isValidName(" A "));
    }

    @Test public void titulo_entre_5_y_80() {
        assertTrue(ValidationUtils.isValidTitle("Foco fundido"));
        assertFalse(ValidationUtils.isValidTitle("Foco"));
        assertFalse(ValidationUtils.isValidTitle(new String(new char[81]).replace('\0', 'x')));
    }

    @Test public void descripcion_entre_10_y_500() {
        assertTrue(ValidationUtils.isValidDescription("El foco del pasillo B no enciende"));
        assertFalse(ValidationUtils.isValidDescription("corto"));
        assertFalse(ValidationUtils.isValidDescription(null));
    }

    @Test public void coordenadas() {
        assertTrue(ValidationUtils.isValidCoordinates(20.5888, -100.3899));
        assertFalse(ValidationUtils.isValidCoordinates(0, 0));
        assertFalse(ValidationUtils.isValidCoordinates(91, 10));
        assertFalse(ValidationUtils.isValidCoordinates(10, -181));
    }

    @Test public void incidencia_nace_pendiente() {
        assertEquals(Incident.STATUS_PENDING, new Incident().getStatus());
    }

    @Test public void usuario_rol() {
        User u = new User();
        assertFalse(u.isAdmin());
        u.setRole(User.ROLE_ADMIN);
        assertTrue(u.isAdmin());
    }
}
