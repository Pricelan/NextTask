package io.github.pricelan.nexttask.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("")
@PageTitle("Startseite | NextTask")
@PermitAll
public class StartseiteView extends VerticalLayout {

    public StartseiteView() {
        add(new H2("Meine Projekte"));
        add(new H2("Meine Aufgaben"));
    }


}
