package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.spring.security.AuthenticationContext;
import io.github.pricelan.nexttask.service.BenutzerkontoService;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import jakarta.annotation.security.PermitAll;

@Layout
@PermitAll
public class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;
    private final BenutzerkontoService benutzerkontoService;

    public MainLayout(AuthenticationContext authenticationContext, BenutzerkontoService benutzerkontoService) {
        this.authenticationContext = authenticationContext;
        this.benutzerkontoService = benutzerkontoService;

        addToNavbar(erstelleKopfzeile());
        addToDrawer(erstelleSeitenleiste());
    }

    private Component erstelleKopfzeile() {
        H1 title = new H1("NextTask");
        title.addClassName("nt-titel");
        String email = authenticationContext.getPrincipalName().orElse("");
        BenutzerInfoDto info = benutzerkontoService.findeBenutzerInfo(email);
        Span mandant = new Span(info.mandant());
        mandant.addClassName("nt-chip");
        Span name = new Span(info.benutzername());
        Span systemrolle = new Span(Anzeige.rolle(info.rolle()));
        Button abmelden = new Button("Abmelden", e -> authenticationContext.logout());
        Avatar avatar = new Avatar(info.benutzername());
        Span logo = new Span("NT");
        VerticalLayout benutzer = new VerticalLayout(name, systemrolle);
        benutzer.setPadding(false);
        benutzer.setSpacing(false);
        HorizontalLayout links = new HorizontalLayout(logo, title, mandant);
        logo.addClassName("nt-logo");
        HorizontalLayout rechts = new HorizontalLayout(avatar, benutzer, abmelden);
        HorizontalLayout layout = new HorizontalLayout(links, rechts);
        links.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setWidthFull();
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return layout;
    }

    private Component erstelleSeitenleiste() {
        SideNav hauptmenue = new SideNav();
        hauptmenue.setLabel("Hauptmenü");
        hauptmenue.addItem(new SideNavItem("Startseite", ""));

        SideNavItem projekte = new SideNavItem("Projekte", "projekte");
        projekte.setMatchNested(true);
        hauptmenue.addItem(projekte);

        hauptmenue.addItem(new SideNavItem("Aufgaben", "aufgaben"));

        VerticalLayout seitenleiste = new VerticalLayout(hauptmenue);

        if (authenticationContext.hasRole("ADMIN")) {
            SideNav administration = new SideNav();
            administration.setLabel("Administration");
            administration.addItem(new SideNavItem("Benutzerverwaltung", "benutzer"));
            seitenleiste.add(administration);
        }
        return seitenleiste;
    }
}
