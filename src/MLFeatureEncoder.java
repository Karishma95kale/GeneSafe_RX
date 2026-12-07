import java.util.*;

public class MLFeatureEncoder {

    public static int encodeCyp2c9(String genotype) {
        if (genotype == null) return 0;
        String g = genotype.trim();
        if (g.equals("*1/*1")) return 0;
        if (g.equals("*1/*2")) return 1;
        if (g.equals("*1/*3") || g.equals("*1/*5") || g.equals("*1/*6") ||
            g.equals("*1/*11") || g.equals("*1/*13") || g.equals("*1/*14")) return 2;
        if (g.equals("*2/*2") || g.equals("*2/*3") || g.equals("*3/*3")) return 3;
        return 0; // Default to normal
    }

    public static int encodeVkorc1(String genotype) {
        if (genotype == null) return 0;
        String g = genotype.trim();
        if (g.equalsIgnoreCase("G/G")) return 0;
        if (g.equalsIgnoreCase("A/G")) return 1;
        if (g.equalsIgnoreCase("A/A")) return 2;
        return 0; // Default to normal
    }

    public static int encodeGender(String gender) {
        if (gender == null) return 0;
        if (gender.equalsIgnoreCase("Female") || gender.equalsIgnoreCase("F") || gender.equals("1")) return 1;
        return 0; // Default Male
    }

    public static Map<String, Object> createFeatureMap(Patient p, String metabolism, String sensitivity) {
        Map<String, Object> map = new LinkedHashMap<>();
        int cypEnc = encodeCyp2c9(p.getCyp2c9());
        int vkorEnc = encodeVkorc1(p.getVkorc1());
        int genderEnc = encodeGender(p.getGender());
        int f1 = RiskCalculator.calculateF1(metabolism != null ? metabolism : "Normal metabolism",
                                             sensitivity != null ? sensitivity : "Normal sensitivity");

        map.put("cyp2c9_encoded", cypEnc);
        map.put("vkorc1_encoded", vkorEnc);
        map.put("age", p.getAge());
        map.put("gender_encoded", genderEnc);
        map.put("weight", p.getWeight());
        map.put("f1", f1);
        return map;
    }
}
