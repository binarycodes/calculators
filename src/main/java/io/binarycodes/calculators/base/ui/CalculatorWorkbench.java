package io.binarycodes.calculators.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

/**
 * Arranges a calculator as inputs beside results, so the figures stay in view
 * while the numbers behind them are edited. {@code workbench.css} stacks the two
 * columns when there is no room for both.
 */
public class CalculatorWorkbench extends Div {

    private final Div inputs = new Div();
    private final Div results = new Div();

    public CalculatorWorkbench(Component... inputComponents) {
        addClassName("calculator-workbench");
        this.inputs.addClassName("calculator-inputs");
        this.results.addClassName("calculator-results");
        this.inputs.add(inputComponents);
        add(this.inputs, this.results);
    }

    public void addResults(Component... resultComponents) {
        this.results.add(resultComponents);
    }
}
