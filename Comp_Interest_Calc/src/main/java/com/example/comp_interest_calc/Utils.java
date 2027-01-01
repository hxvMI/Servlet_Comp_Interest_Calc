package com.example.comp_interest_calc;

/** Validates calculator inputs and computes compound interest. */
public class Utils {

    /** Parses the form values, calculates the rounded balance, and stores the result. */
    protected static double calculateInterest(String principle, String interest, String years, String perYear) {
        // Convert form inputs to numeric values.
        double principleD = Double.parseDouble(principle);
        double interestPercentD = Double.parseDouble(interest)/100; // Convert percent to a decimal rate.
        int yearsInt = Integer.parseInt(years);
        int perYearInt = Integer.parseInt(perYear);

        // Apply the compound-interest formula.
        double result = principleD * Math.pow(1 + (interestPercentD / perYearInt), (perYearInt * yearsInt));
        result = Math.round(result);
        // Persist the calculation and its inputs.
        HistoryItem historyItem = new HistoryItem(principleD, interestPercentD, yearsInt, perYearInt, result);
        HistoryItemRepo.insertItem(historyItem);

        return result;
    }

    /** Checks that all required inputs are present and not blank. */
    protected static boolean checkInput(String principle, String interest, String years, String perYear) {
        if (principle == null || interest == null || years == null || perYear == null || principle.isBlank() || interest.isBlank() || years.isBlank() || perYear.isBlank())
            return false;
        else
            return true;
    }
}
