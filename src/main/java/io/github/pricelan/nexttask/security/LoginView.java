package io.github.pricelan.nexttask.security;

import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "login", autoLayout = false)
@PageTitle("Login | NextTask")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        loginForm.setAction("login");
        loginForm.setForgotPasswordButtonVisible(false);
        LoginI18n i18n = new LoginI18n();

        LoginI18n.Form form = new LoginI18n.Form();
        form.setTitle("NextTask");
        form.setUsername("E-Mail");
        form.setPassword("Passwort");
        form.setSubmit("Anmelden");
        i18n.setForm(form);

        LoginI18n.ErrorMessage fehlermeldung = new LoginI18n.ErrorMessage();
        fehlermeldung.setTitle("Anmeldung fehlgeschlagen");
        fehlermeldung.setMessage("E-Mail oder Passwort ist falsch.");
        i18n.setErrorMessage(fehlermeldung);

        loginForm.setI18n(i18n);
        add(loginForm);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean fehler = event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error");
        loginForm.setError(fehler);
    }
}



