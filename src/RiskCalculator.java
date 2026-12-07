import java.util.Map;

public class RiskCalculator {

    public static int calculateF1(
            String metabolism,
            String sensitivity) {

        int f1 = 0;

        if (!metabolism.equals("Normal metabolism"))
            f1++;

        if (!sensitivity.equals("Normal sensitivity"))
            f1++;

        return f1;
    }


    public static int calculateF2(
            Map<String, Integer> weightMap,
            String metabolism,
            String sensitivity) {

        return weightMap.get(metabolism)
                + weightMap.get(sensitivity);
    }


    public static int calculateF3(
            String metabolism,
            String sensitivity) {

        if (metabolism.contains("Slow")
                || sensitivity.contains("High"))
            return 1;

        return 0;
    }


    public static String classifyRisk(
            int f2,
            int f3) {

        if (f2 >= 60 || f3 == 1)
            return "HIGH";

        else if (f2 >= 30)
            return "MODERATE";

        else
            return "SAFE";
    }

    public static String calculateCombinedRisk(String ruleRisk, String mlRisk) {
        if (mlRisk == null || mlRisk.equals("UNKNOWN")) {
            return ruleRisk;
        }

        String normRule = ruleRisk.equalsIgnoreCase("SAFE") ? "LOW" : ruleRisk.toUpperCase();
        String normMl = mlRisk.toUpperCase();

        if (normRule.equals(normMl)) {
            return normRule;
        }

        // Higher risk tier takes precedence for safety
        int ruleRank = getRiskRank(normRule);
        int mlRank = getRiskRank(normMl);

        return ruleRank >= mlRank ? normRule : normMl;
    }

    public static String getConsensusStatus(String ruleRisk, String mlRisk) {
        if (mlRisk == null || mlRisk.equals("UNKNOWN")) {
            return "ML API Unavailable (Rule Engine Fallback)";
        }

        String normRule = ruleRisk.equalsIgnoreCase("SAFE") ? "LOW" : ruleRisk.toUpperCase();
        String normMl = mlRisk.toUpperCase();

        if (normRule.equals(normMl)) {
            return "Concordant (Rule Engine & ML Agree)";
        } else {
            return "Discordant (Higher Risk Tier Selected for Safety Priority)";
        }
    }

    private static int getRiskRank(String risk) {
        if (risk.equalsIgnoreCase("HIGH")) return 3;
        if (risk.equalsIgnoreCase("MODERATE")) return 2;
        return 1; // LOW or SAFE
    }
}