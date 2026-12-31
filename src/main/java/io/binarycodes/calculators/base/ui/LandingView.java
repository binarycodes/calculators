package io.binarycodes.calculators.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import io.binarycodes.calculators.base.i18n.Translations;

/**
 * Landing page that introduces the calculators in the app and lets the user
 * pick one by the question it answers. Links are populated from the
 * {@code @Menu}-annotated routes, so a new calculator appears here without
 * edits to this file.
 */
@Route("")
@AnonymousAllowed
public class LandingView extends VerticalLayout implements HasDynamicTitle {

    public LandingView() {
        addClassName("landing-view");
        setWidthFull();
        setPadding(true);
        setSpacing(true);

        final Paragraph subheading = new Paragraph(getTranslation("landing.subheading"));
        subheading.addClassName("landing-subheading");
        add(new H1(getTranslation("landing.heading")), subheading);

        final Div groups = new Div();
        groups.addClassName("landing-groups");
        for (final CalculatorGroup group : CalculatorGroup.values()) {
            groups.add(section(group));
        }
        add(groups);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("app.name");
    }

    private Component section(CalculatorGroup group) {
        final Section section = new Section(new H2(getTranslation(group.titleKey())));
        section.addClassName("landing-group");
        MenuConfiguration.getMenuEntries().stream()
                .filter(entry -> entry.menuClass() != LandingView.class)
                .filter(entry -> CalculatorGroup.forRoute(MenuTitles.stripLeadingSlash(entry.path())) == group)
                .map(LandingView::calculatorLink)
                .forEach(section::add);
        return section;
    }

    private static Component calculatorLink(MenuEntry entry) {
        final Span icon = new Span(iconFor(entry.icon()));
        icon.addClassName("landing-link-icon");

        final Span question = new Span(questionFor(entry));
        question.addClassName("landing-link-question");
        final Span name = new Span(MenuTitles.titleFor(entry));
        name.addClassName("landing-link-name");
        final Div text = new Div(question, name);
        text.addClassName("landing-link-text");

        final Icon arrow = VaadinIcon.ARROW_RIGHT.create();
        arrow.addClassName("landing-link-arrow");

        final RouterLink link = new RouterLink();
        link.setRoute(entry.menuClass());
        link.add(icon, text, arrow);
        link.addClassName("landing-link");
        return link;
    }

    private static Component iconFor(String iconName) {
        if (iconName == null || iconName.isBlank()) {
            return VaadinIcon.CIRCLE.create();
        }
        try {
            final String[] parts = iconName.split(":", 2);
            if (parts.length == 2 && "vaadin".equalsIgnoreCase(parts[0])) {
                return VaadinIcon.valueOf(parts[1].toUpperCase().replace('-', '_')).create();
            }
        } catch (final Exception ignored) { /* fall through */ }
        return VaadinIcon.CIRCLE.create();
    }

    private static String questionFor(MenuEntry entry) {
        final String key = "landing.question." + MenuTitles.stripLeadingSlash(entry.path());
        final String translated = Translations.get(key);
        return translated.equals(key) ? MenuTitles.titleFor(entry) : translated;
    }
}
