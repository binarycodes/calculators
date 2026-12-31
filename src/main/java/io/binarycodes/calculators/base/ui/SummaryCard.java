package io.binarycodes.calculators.base.ui;

import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.Span;
import io.binarycodes.calculators.base.common.Status;

/**
 * One labelled figure in a calculator's {@link AnswerPanel}.
 * The label is the card title; {@link #setLabel} updates it live. Setting a
 * {@link Status} tints the value via the {@code status} attribute, which
 * {@code answer-panel.css} reads to pick a colour.
 */
public class SummaryCard extends Card {
    private final Span value = new Span();
    private final Span subtitle = new Span();

    public SummaryCard(String labelText) {
        addClassName("summary-card");
        setTitle(labelText);
        this.value.addClassName("summary-card-value");
        this.subtitle.addClassName("summary-card-subtitle");
        this.subtitle.setVisible(false);
        add(this.value, this.subtitle);
    }

    public void setLabel(String text) {
        setTitle(text);
    }

    public void setValue(String text, Status status) {
        this.value.setText(text);

        if (status != null) {
            this.getElement().setAttribute("status", status.toString().toLowerCase());
        } else {
            this.getElement().removeAttribute("status");
        }
    }

    /**
     * Optional muted second line under the value (e.g. the same figure in
     * today's money). Pass {@code null} or blank to hide it.
     */
    public void setSecondaryText(String text) {
        final boolean present = text != null && !text.isBlank();
        this.subtitle.setText(present ? text : "");
        this.subtitle.setVisible(present);
    }
}
