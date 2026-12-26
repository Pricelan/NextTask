package io.github.pricelan.nexttask.ui;


import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.AufgabeService;
import io.github.pricelan.nexttask.service.MitgliedschaftService;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.*;
import jakarta.annotation.security.PermitAll;

import java.util.Objects;
import java.util.UUID;

@Route("projekte/detail")
@PageTitle("Projektdetails | NextTask")
@PermitAll
public class ProjektDetailView extends VerticalLayout implements HasUrlParameter<String> {

    private final ProjektService projektService;
    private final AufgabeService aufgabeService;
    private final Grid<AufgabeDto> aufgaben = new Grid<>(AufgabeDto.class, false);
    private final String email;
    private final Span fortschrittText = new Span();
    private final ProgressBar fortschrittBalken = new ProgressBar();
    private final Grid<MitgliedDto> mitglieder = new Grid<>(MitgliedDto.class, false);
    private final MitgliedschaftService mitgliedschaftService;

    private UUID projektId;

    private final H2 titel = new H2();
    private final Span status = new Span();
    private final Button bearbeiten = new Button("Projekt bearbeiten");
    private final Button neueAufgabe = new Button("+ Neue Aufgabe");
    private final Button mitgliedHinzufuegen = new Button("+ Mitglied hinzufügen");
    private Grid.Column<AufgabeDto> aktionSpalte;
    private final Span fortschrittProzent = new Span();

    public ProjektDetailView(AuthenticationContext authenticationContext, ProjektService projektService, AufgabeService aufgabeService, MitgliedschaftService mitgliedschaftService) {
        this.projektService = projektService;
        this.email = authenticationContext.getPrincipalName().orElse("");
        this.aufgabeService = aufgabeService;
        this.mitgliedschaftService = mitgliedschaftService;
        status.addClassName("nt-badge");
        bearbeiten.addClickListener(e -> UI.getCurrent().navigate(ProjektBearbeitenView.class, projektId.toString()));
        HorizontalLayout kopfzeile = new HorizontalLayout(titel, status, bearbeiten);
        kopfzeile.setAlignItems(FlexComponent.Alignment.CENTER);
        HorizontalLayout fortschrittZeile = new HorizontalLayout(fortschrittText,  fortschrittProzent);
        fortschrittZeile.setWidthFull();
        fortschrittZeile.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        add(kopfzeile);
        Div fortschrittKarte = new Div(new H3("Fortschritt"), fortschrittZeile, fortschrittBalken);
        fortschrittKarte.addClassName("nt-karte");
        add(fortschrittKarte);
        mitglieder.addColumn(MitgliedDto::benutzername).setHeader("Benutzername");
        mitglieder.addColumn(MitgliedDto::projektrolle).setHeader("Rolle");
        mitglieder.setAllRowsVisible(true);
        mitgliedHinzufuegen.addClickListener(e -> oeffneMitgliedDialog());
        HorizontalLayout mitgliederKopf = new HorizontalLayout(new H3("Mitglieder"), mitgliedHinzufuegen);
        mitgliederKopf.setAlignItems(FlexComponent.Alignment.CENTER);
        mitgliederKopf.setWidthFull();
        mitgliederKopf.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        Div mitgliederKarte = new Div(mitgliederKopf, mitglieder);
        mitgliederKarte.addClassName("nt-karte");
        add(mitgliederKarte);
        aufgaben.addColumn(AufgabeDto::name).setHeader("Aufgabe");
        aufgaben.addComponentColumn(dto -> Anzeige.statusBadge(dto.status())).setHeader("Status");
        aufgaben.setItemDetailsRenderer(new ComponentRenderer<>(dto ->
                new Span(Objects.requireNonNullElse(dto.beschreibung(), "Keine Beschreibung"))));
        aktionSpalte = aufgaben.addComponentColumn(dto -> new Button("Bearbeiten", e -> oeffneAufgabeDialog(dto))).setHeader("Aktion");
        aufgaben.setAllRowsVisible(true);
        neueAufgabe.addClickListener(e -> oeffneAufgabeDialog(null));

        HorizontalLayout aufgabenKopf = new HorizontalLayout(new H3("Aufgaben"), neueAufgabe);
        aufgabenKopf.setAlignItems(FlexComponent.Alignment.CENTER);
        aufgabenKopf.setWidthFull();
        aufgabenKopf.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        Div aufgabenKarte = new Div(aufgabenKopf, aufgaben);
        aufgabenKarte.addClassName("nt-karte");
        add(aufgabenKarte);


    }


    private void ladeAufgaben() {
        aufgaben.setItems(aufgabeService.findeAufgabenImProjekt(email, projektId));
    }

    private void ladeProjekt() {

        ProjektDetailDto projekt = projektService.findeProjekt(email, projektId);
        boolean darfVerwalten = projekt.istLeitung() && !projekt.archiviert();
        titel.setText(projekt.name());
        status.setText(projekt.archiviert() ? "archiviert" : "aktiv");
        bearbeiten.setVisible(darfVerwalten);
        mitgliedHinzufuegen.setVisible(darfVerwalten);
        neueAufgabe.setVisible(!projekt.archiviert());
        aktionSpalte.setVisible(!projekt.archiviert());

        long erledigt = projekt.erledigteAufgaben();
        long gesamt = projekt.aufgabenGesamt();
        double anteil = (gesamt == 0) ? 0 : (double) erledigt / gesamt;
        fortschrittText.setText(erledigt + " von " + gesamt + " Aufgaben erledigt");
        fortschrittProzent.setText(Math.round(anteil * 100) + " %");
        status.setClassName("nt-badge-archiviert", projekt.archiviert());
        fortschrittBalken.setValue(anteil);
    }

    private void ladeMitglieder() {
        mitglieder.setItems(mitgliedschaftService.findeMitglieder(email, projektId));
    }


    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        try {
            projektId = UUID.fromString(parameter);
            ladeProjekt();
            ladeMitglieder();
            ladeAufgaben();
        } catch (RuntimeException ex) {
            Notification.show("Projekt nicht verfügbar", 5000, Notification.Position.TOP_CENTER);
            event.forwardTo(StartseiteView.class);
        }
    }

    private void oeffneAufgabeDialog(AufgabeDto aufgabe) {
        boolean neu = (aufgabe == null);

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(neu ? "Aufgabe erstellen" : "Aufgabe bearbeiten");

        TextField titelFeld = new TextField("Titel");
        TextArea beschreibungFeld = new TextArea("Beschreibung");
        Select<AufgabenStatusDto> statusFeld = new Select<>();
        statusFeld.setLabel("Status");
        statusFeld.setItems(AufgabenStatusDto.values());
        statusFeld.setItemLabelGenerator(Anzeige::status);   // zeigt "in Bearbeitung" statt IN_BEARBEITUNG

        if (neu) {
            statusFeld.setValue(AufgabenStatusDto.OFFEN);
            statusFeld.setReadOnly(true);           // beim Anlegen immer "offen", wie im Mockup
        } else {
            titelFeld.setValue(aufgabe.name());
            beschreibungFeld.setValue(Objects.requireNonNullElse(aufgabe.beschreibung(), ""));
            statusFeld.setValue(aufgabe.status());
        }
        dialog.add(new FormLayout(titelFeld, beschreibungFeld, statusFeld));

        Button speichern = new Button("Speichern", e -> {
            try {
                if (neu) {
                    aufgabeService.aufgabeAnlegen(email, projektId, titelFeld.getValue(), beschreibungFeld.getValue());
                } else {
                    aufgabeService.aufgabeBearbeiten(email, aufgabe.id(), titelFeld.getValue(), beschreibungFeld.getValue(), statusFeld.getValue());
                }
                Notification.show("Aufgabe gespeichert");
                dialog.close();
                ladeAufgaben();
                ladeProjekt();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });
        Button abbrechen = new Button("Abbrechen", e -> dialog.close());
        dialog.getFooter().add(abbrechen, speichern);
        dialog.open();
    }

    private void oeffneMitgliedDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Mitarbeiter:in hinzufügen");
        ComboBox<BenutzerAuswahlDto> auswahl = new ComboBox<>("Mitarbeiter:in");
        auswahl.setItems(mitgliedschaftService.findeMoeglicheMitglieder(email, projektId));
        auswahl.setItemLabelGenerator(BenutzerAuswahlDto::benutzername);
        dialog.add(auswahl);

        Button hinzufuegen = new Button("Hinzufügen", e -> {
            if (auswahl.getValue() == null) {
                Notification.show("Bitte eine Person auswählen");
                return;
            }
            try {
                mitgliedschaftService.mitgliedHinzufuegen(email, projektId, auswahl.getValue().email());
                Notification.show("Mitarbeiter:in hinzugefügt");
                dialog.close();
                ladeMitglieder();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });
        dialog.getFooter().add(new Button("Abbrechen", e -> dialog.close()), hinzufuegen);
        dialog.open();

    }

}
