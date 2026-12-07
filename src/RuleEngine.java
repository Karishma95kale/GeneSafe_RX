import java.util.Map;

public class RuleEngine {

    public String getMeaning(
            Map<String, String> genotypeMap,
            String gene,
            String genotype) {

        return genotypeMap.get(gene + "_" + genotype);
    }
}