package mx.edu.itq.fixitq;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import mx.edu.itq.fixitq.ui.LoginActivity;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Before
    public void signOut() {
        // Garantiza que la pantalla de login se muestre (sin sesión previa)
        FirebaseAuth.getInstance().signOut();
    }

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void camposVacios_muestranErrores() {
        onView(withId(R.id.btnLogin)).perform(click());
        onView(withText(R.string.error_invalid_email)).check(matches(isDisplayed()));
        onView(withText(R.string.error_invalid_password)).check(matches(isDisplayed()));
    }

    @Test
    public void correoInvalido_muestraError() {
        onView(withId(R.id.etEmail)).perform(typeText("correo-malo"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.btnLogin)).perform(click());
        onView(withText(R.string.error_invalid_email)).check(matches(isDisplayed()));
    }

    @Test
    public void botonRegistro_abrePantallaDeRegistro() {
        onView(withId(R.id.btnGoRegister)).perform(click());
        onView(withId(R.id.btnRegister)).check(matches(isDisplayed()));
    }
}
