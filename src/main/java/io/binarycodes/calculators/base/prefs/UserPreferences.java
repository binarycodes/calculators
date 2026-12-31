package io.binarycodes.calculators.base.prefs;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.WebStorage;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import io.binarycodes.calculators.base.money.SupportedCurrency;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Per-session user preferences (currency / theme). Persisted to browser
 * localStorage under the key {@value #STORAGE_KEY} as compact JSON so that
 * they survive across sessions on the same browser.
 *
 * <p>Listeners registered via {@link #addChangeListener} are invoked on any
 * change. The bean is {@code VaadinSessionScope} so each browser session has
 * its own instance, but values are loaded from localStorage on first access.
 */
@Component
@VaadinSessionScope
public class UserPreferences {

    static final String STORAGE_KEY = "rc_prefs";

    private SupportedCurrency supportedCurrency = SupportedCurrency.INR;
    private Theme theme = Theme.LIGHT;
    private boolean loaded = false;

    private final List<Consumer<UserPreferences>> listeners = new ArrayList<>();

    public SupportedCurrency currency() {
        return this.supportedCurrency;
    }

    public Theme theme() {
        return this.theme;
    }

    public void setCurrency(SupportedCurrency c) {
        if (c == null || c == this.supportedCurrency) {
            return;
        }
        this.supportedCurrency = c;
        notifyAndPersist();
    }

    public void setTheme(Theme t) {
        if (t == null || t == this.theme) {
            return;
        }
        this.theme = t;
        notifyAndPersist();
    }

    public void addChangeListener(Consumer<UserPreferences> l) {
        this.listeners.add(l);
    }

    /**
     * Load prefs from browser localStorage. Must be called from an active UI
     * context (e.g. inside {@code AfterNavigationEvent}, {@code UI.access},
     * or an attach listener). Idempotent.
     */
    public void loadFromBrowser(Runnable onLoaded) {
        if (this.loaded) {
            // Preferences outlive the page within a session, but a reload starts
            // with a bare document, so the theme class has to be put back.
            applyToClient();
            if (onLoaded != null) {
                onLoaded.run();
            }
            return;
        }
        final UI ui = UI.getCurrent();
        if (ui == null) {
            this.loaded = true;
            if (onLoaded != null) {
                onLoaded.run();
            }
            return;
        }
        WebStorage.getItem(STORAGE_KEY, raw -> {
            if (raw != null && !raw.isBlank()) {
                parseJson(raw);
            }
            this.loaded = true;
            // Apply to client (theme class) and notify view listeners.
            applyToClient();
            // Iterate a snapshot — a listener may attach a new component (e.g.
            // form rebuild creating fresh MoneyField instances) which in turn
            // subscribes back to this list, and direct iteration would throw
            // ConcurrentModificationException.
            new ArrayList<>(this.listeners).forEach(l -> l.accept(this));
            if (onLoaded != null) {
                onLoaded.run();
            }
        });
    }

    /**
     * Apply theme class to the document via JS.
     */
    public void applyToClient() {
        final UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        ui.getPage().executeJs(
                "document.documentElement.classList.toggle('dark', $0);",
                this.theme == Theme.DARK);
    }

    private void notifyAndPersist() {
        applyToClient();
        // Snapshot iteration — see loadFromBrowser comment.
        new ArrayList<>(this.listeners).forEach(l -> l.accept(this));
        persist();
    }

    private void persist() {
        final UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        final String json = "{\"currency\":\"" + this.supportedCurrency.name() +
                "\",\"theme\":\"" + this.theme.name().toLowerCase() + "\"}";
        WebStorage.setItem(STORAGE_KEY, json);
    }

    private void parseJson(String raw) {
        // Lightweight parse: no Jackson dep needed for two known fields.
        final String curMatch = match(raw, "\"currency\"\\s*:\\s*\"([A-Z]+)\"");
        if (curMatch != null) {
            try {
                this.supportedCurrency = SupportedCurrency.valueOf(curMatch);
            } catch (final Exception ignore) {
            }
        }

        final String themeMatch = match(raw, "\"theme\"\\s*:\\s*\"(\\w+)\"");
        if (themeMatch != null) {
            this.theme = "dark".equalsIgnoreCase(themeMatch) ? Theme.DARK : Theme.LIGHT;
        }
    }

    private static String match(String s, String regex) {
        final var m = java.util.regex.Pattern.compile(regex).matcher(s);
        return m.find() ? m.group(1) : null;
    }
}
