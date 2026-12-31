package io.binarycodes.calculators.base.ui;

import java.util.Set;

/**
 * The sections calculators are listed under on the landing page. A route that no
 * section claims lands in {@link #BORROW_AND_COMPARE}, so a new calculator is
 * always listed somewhere.
 */
enum CalculatorGroup {

    SAVE_AND_INVEST("landing.group.saveAndInvest"),
    BORROW_AND_COMPARE("landing.group.borrowAndCompare");

    private static final Set<String> SAVING_ROUTES = Set.of("retirement", "goal", "investment", "xirr");

    private final String titleKey;

    CalculatorGroup(String titleKey) {
        this.titleKey = titleKey;
    }

    String titleKey() {
        return this.titleKey;
    }

    static CalculatorGroup forRoute(String route) {
        return SAVING_ROUTES.contains(route) ? SAVE_AND_INVEST : BORROW_AND_COMPARE;
    }
}
