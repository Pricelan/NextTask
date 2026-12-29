package io.github.pricelan.nexttask.ui;


import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import jakarta.annotation.security.PermitAll;

@Route("projekte")
@PageTitle("Projekte | NextTask")
@PermitAll
public class ProjekteView extends VerticalLayout {

    private final ProjektService projektService;
    private final String email;
    private final Grid<ProjektUebersichtDto> grid = new Grid<>(ProjektUebersichtDto.class, false);
    private final RadioButtonGroup<String> filter = new RadioButtonGroup<>();


    public ProjekteView(AuthenticationContext authenticationContext, ProjektService projektService) {
        this.projektService = projektService;
        this.email = authenticationContext.getPrincipalName().orElse("");

        boolean istProjektleitung = authenticationContext.hasRole("PROJEKTLEITUNG");
        filter.setItems("Aktiv", "Archiviert");
        filter.addThemeVariants(RadioGroupVariant.AURA_HORIZONTAL);
        filter.setValue("Aktiv");
        filter.addValueChangeListener(e -> ladeProjekt());

        grid.addColumn(ProjektUebersichtDto::name).setHeader("Projekt");
        grid.addColumn(ProjektUebersichtDto::projektleitung).setHeader("Projektleitung");
        grid.addComponentColumn(dto -> {
            ProgressBar balken = new ProgressBar();
            balken.setValue(dto.fortschritt()/100.0);
            Span prozent = new Span(dto.fortschritt() + " %");
            HorizontalLayout zelle = new HorizontalLayout(balken, prozent);
            zelle.setAlignItems(FlexComponent.Alignment.CENTER);
            return zelle;
        }).setHeader("Fortschritt");

        grid.addColumn(ProjektUebersichtDto::offeneAufgaben).setHeader("Offene Aufgaben");
        Grid.Column<ProjektUebersichtDto> aktion = grid.addComponentColumn(dto -> {
            Button bearbeiten = new Button("Bearbeiten", e -> UI.getCurrent().navigate(ProjektBearbeitenView.class, dto.id().toString()));
            bearbeiten.setVisible(!dto.archiviert());
            Button umschalten = new Button(dto.archiviert() ? "Reaktivieren" : "Archivieren", e -> {
                try {
                    if (dto.archiviert()) {
                        projektService.projektReaktivieren(email, dto.id());
                    } else {
                        projektService.projektArchivieren(email, dto.id());
                    }
                    Meldung.erfolg(dto.archiviert() ? "Projekt reaktiviert" : "Projekt archiviert");
                    ladeProjekt();
                } catch (RuntimeException ex) {
                    Meldung.fehler(ex.getMessage());
                }
            });
            return new HorizontalLayout(bearbeiten, umschalten);
        }).setHeader("Aktion");
        aktion.setVisible(istProjektleitung);
        grid.addItemClickListener(e -> UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().id().toString()));
        grid.setAllRowsVisible(true);
        Button neu = new Button("+ Neues Projekt", e -> UI.getCurrent().navigate(ProjektAnlegenView.class));
        neu.addThemeName("primary");
        neu.setVisible(istProjektleitung);

        Span untertitel = new Span("Alle Projekte, an denen Sie beteiligt sind");
        untertitel.addClassName("nt-untertitel");
        HorizontalLayout titel = new HorizontalLayout(new H2("Projekte"), untertitel);
        titel.setAlignItems(FlexComponent.Alignment.BASELINE);

        HorizontalLayout kopf = new HorizontalLayout(titel,neu);
        kopf.setWidthFull();
        kopf.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        kopf.setAlignItems(FlexComponent.Alignment.CENTER);

        Div karte = new Div(filter, grid);
        karte.addClassName("nt-karte");
        add(kopf,karte);
        ladeProjekt();

    }

    private void ladeProjekt() {
        boolean archiviert = "Archiviert".equals(filter.getValue());
        grid.setItems(projektService.findeMeineProjekte(email, archiviert));
    }


}
