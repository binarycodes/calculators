package io.binarycodes.calculators.base.ui;

import com.vaadin.flow.component.html.Div;

/**
 * The calculator's answer: one headline figure with the supporting figures
 * listed beside it. {@code answer-panel.css} keeps it in view while the inputs
 * are edited.
 */
public class AnswerPanel extends Div {

    public AnswerPanel(SummaryCard headline, SummaryCard... supportingFigures) {
        addClassName("answer-panel");
        headline.addClassName("answer-headline");

        final Div details = new Div(supportingFigures);
        details.addClassName("answer-details");
        add(headline, details);
    }
}
