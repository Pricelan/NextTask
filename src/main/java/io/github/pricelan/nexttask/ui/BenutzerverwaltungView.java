package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.BenutzerkontoService;
import io.github.pricelan.nexttask.service.dto.BenutzerUebersichtDto;
import io.github.pricelan.nexttask.service.dto.SystemrolleDto;
import jakarta.annotation.security.RolesAllowed;


@Route("benutzer")
@PageTitle("Benutzerverwaltung | NextTask")
@RolesAllowed("ADMIN")
public class BenutzerverwaltungView extends VerticalLayout {


    private final BenutzerkontoService benutzerkontoService;
    private final String email;
    private final Grid<BenutzerUebersichtDto> grid = new Grid<>(BenutzerUebersichtDto.class, false);

    public BenutzerverwaltungView(AuthenticationContext authenticationContext, BenutzerkontoService benutzerkontoService) {
        this.benutzerkontoService = benutzerkontoService;
        this.email = authenticationContext.getPrincipalName().orElse("");

        grid.addColumn(BenutzerUebersichtDto::benutzername).setHeader("Benutzername");
        grid.addColumn(BenutzerUebersichtDto::email).setHeader("E-Mail");
        grid.addColumn(dto -> Anzeige.rolle(dto.systemrolle())).setHeader("Systemrolle");
        grid.setAllRowsVisible(true);

        Button neue = new Button("+ Konto anlegen", e -> oeffneDialog());
        neue.addThemeName("primary");

        Span untertitel = new Span("Konten und Systemrollen im Mandanten");
        untertitel.addClassName("nt-untertitel");
        HorizontalLayout titel = new HorizontalLayout(new H2("Benutzerverwaltung"), untertitel);
        titel.setAlignItems(FlexComponent.Alignment.BASELINE);

        HorizontalLayout kopf = new HorizontalLayout(titel, neue);
        kopf.setWidthFull();
        kopf.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        kopf.setAlignItems(FlexComponent.Alignment.CENTER);

        Div karte = new Div(grid);
        karte.addClassName("nt-karte");
        add(kopf, karte);


        grid.addComponentColumn(dto -> new Button("Rolle ändern", e -> oeffneRollenDialog(dto)))
                .setHeader("Aktion");

        ladeBenutzer();
    }

    private void ladeBenutzer() {
        grid.setItems(benutzerkontoService.findeBenutzerImMandanten(email));
    }

    private void oeffneDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Konto anlegen");

        TextField benutzernameFeld = new TextField("Benutzername");
        EmailField emailFeld = new EmailField("E-Mail");
        PasswordField passwordFeld = new PasswordField("Passwort");
        Select<SystemrolleDto> rolleFeld = new Select<>();
        rolleFeld.setLabel("Systemrolle");
        rolleFeld.setItems(SystemrolleDto.values());
        rolleFeld.setItemLabelGenerator(r -> Anzeige.rolle(r.name()));
        rolleFeld.setValue(SystemrolleDto.MITARBEITENDE);

        dialog.add(new FormLayout(benutzernameFeld, emailFeld, passwordFeld, rolleFeld));

        Button speichern = new Button("Speichern", e -> {
            try {
                benutzerkontoService.kontoAnlegen(email, emailFeld.getValue(), benutzernameFeld.getValue(), passwordFeld.getValue(), rolleFeld.getValue());
                Meldung.erfolg("Konto angelegt");
                dialog.close();
                ladeBenutzer();

            } catch (RuntimeException ex) {
                Meldung.fehler(ex);
            }
        });
        Button abbrechen = new Button("Abbrechen", e -> dialog.close());
        dialog.getFooter().add(abbrechen, speichern);
        dialog.open();

    }

    private void oeffneRollenDialog(BenutzerUebersichtDto benutzer) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Rolle ändern: " + benutzer.benutzername());

        Select<SystemrolleDto> rolleFeld = new Select<>();
        rolleFeld.setLabel("Systemrolle");
        rolleFeld.setItems(SystemrolleDto.values());
        rolleFeld.setItemLabelGenerator(r -> Anzeige.rolle(r.name()));
        rolleFeld.setValue(SystemrolleDto.valueOf(benutzer.systemrolle()));
        rolleFeld.setWidthFull();
        dialog.setWidth("22rem");
        dialog.add(new FormLayout(rolleFeld));

        Button speichern = new Button("Speichern", e -> {
            try {
                benutzerkontoService.systemrolleAendern(email, benutzer.email(), rolleFeld.getValue());
                Meldung.erfolg("Rolle geändert");
                dialog.close();
                ladeBenutzer();
            } catch (RuntimeException ex) {
                Meldung.fehler(ex);
            }
        });
        dialog.getFooter().add(new Button("Abbrechen", e -> dialog.close()), speichern);
        dialog.open();

    }

}
