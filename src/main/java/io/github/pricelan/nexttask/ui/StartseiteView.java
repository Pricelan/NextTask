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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.AufgabeService;
import io.github.pricelan.nexttask.service.ProjektService;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;
import io.github.pricelan.nexttask.service.dto.MeineAufgabenDto;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import jakarta.annotation.security.PermitAll;

@Route("")
@PageTitle("Startseite | NextTask")
@PermitAll
public class StartseiteView extends VerticalLayout {

    private final AuthenticationContext authenticationContext;
    private final ProjektService projektService;
    private final AufgabeService aufgabeService;

    public StartseiteView(AuthenticationContext authenticationContext, ProjektService projektService, AufgabeService aufgabeService) {
        this.authenticationContext = authenticationContext;
        this.projektService = projektService;
        this.aufgabeService = aufgabeService;
        String email = authenticationContext.getPrincipalName().orElse("");

        Button neuesProjekt = new Button("+ Neues Projekt", e -> UI.getCurrent().navigate(ProjektAnlegenView.class));
        neuesProjekt.addThemeName("primary");
        neuesProjekt.setVisible(authenticationContext.hasRole("PROJEKTLEITUNG"));
        Span projektUntertitel = new Span("Übersicht aller aktiven Projektbeteiligungen");
        projektUntertitel.addClassName("nt-untertitel");
        HorizontalLayout projektTitel = new HorizontalLayout(new H2("Meine Projekte"), projektUntertitel);
        projektTitel.setAlignItems(FlexComponent.Alignment.BASELINE);
        HorizontalLayout projektKopf = new HorizontalLayout(projektTitel, neuesProjekt);
        projektKopf.setWidthFull();
        projektKopf.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        projektKopf.setAlignItems(FlexComponent.Alignment.CENTER);

        Grid<ProjektUebersichtDto> grid = new Grid<>(ProjektUebersichtDto.class, false);
        grid.setAllRowsVisible(true);
        grid.addColumn(ProjektUebersichtDto::name).setHeader("Projekt");
        grid.addColumn(ProjektUebersichtDto::projektleitung).setHeader("Projektleitung");
        grid.addComponentColumn(dto -> {
            ProgressBar balken = new ProgressBar();
            balken.setValue(dto.fortschritt()/100.0);
            Span prozent = new Span(dto.fortschritt() + " %");
            HorizontalLayout zelle = new HorizontalLayout(balken, prozent);
            zelle.setAlignItems(FlexComponent.Alignment.CENTER);
            zelle.setWidthFull();
            return zelle;
        }).setHeader("Fortschritt");
        grid.addColumn(ProjektUebersichtDto::offeneAufgaben).setHeader("Offene Aufgaben");
        grid.addItemClickListener(e -> UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().id().toString()));
        grid.setItems(projektService.findeMeineAktivenProjekte(email));
        Div projektKarte = new Div(grid);
        projektKarte.addClassName("nt-karte");
        add(projektKopf,projektKarte);
        Span aufgabenUntertitel = new Span("Ihnen aktuell zugewiesene Aufgaben");
        aufgabenUntertitel.addClassName("nt-untertitel");
        HorizontalLayout aufgabenKopf = new HorizontalLayout(new H2("Meine Aufgaben"), aufgabenUntertitel);
        aufgabenKopf.setAlignItems(FlexComponent.Alignment.BASELINE);
        Grid<MeineAufgabenDto> aufgabenGrid = new Grid<>(MeineAufgabenDto.class, false);
        aufgabenGrid.setAllRowsVisible(true);
        aufgabenGrid.addColumn(MeineAufgabenDto::name).setHeader("Aufgabe");
        aufgabenGrid.addColumn(MeineAufgabenDto::projektName).setHeader("Projekt");
        aufgabenGrid.addComponentColumn(dto -> Anzeige.statusBadge(dto.status())).setHeader("Status");
        aufgabenGrid.setItems(aufgabeService.findeMeineAufgaben(email).stream()
                .filter(dto -> dto.status() != AufgabenStatusDto.ERLEDIGT)
                .toList());
        aufgabenGrid.addItemDoubleClickListener(e -> UI.getCurrent().navigate(ProjektDetailView.class, e.getItem().projektId().toString()));
        Div aufgabenKarte = new Div(aufgabenGrid);
        aufgabenKarte.addClassName("nt-karte");
        add(aufgabenKopf,aufgabenKarte);


    }


}
