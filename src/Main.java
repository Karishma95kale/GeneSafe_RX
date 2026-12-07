import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            String baseDir = System.getProperty("user.dir");
            System.out.println("Current directory: " + baseDir);
            
            // Go up to project root if in src dir (works for VSCode runner)
            if (baseDir.contains("\\src\\") || baseDir.endsWith("\\src")) {
                baseDir = baseDir.substring(0, baseDir.lastIndexOf("\\src"));
            }
            System.out.println("Corrected baseDir: " + baseDir);
            
            CSVLoader loader = new CSVLoader();
            String dataDir = baseDir + "/data/";

            // Load all CSVs with absolute paths
            Map<String, String> genotypeMap = loader.loadGenotypeRules(dataDir + "genotype_rules.csv");
            Map<String, Integer> weightMap = loader.loadRiskWeights(dataDir + "risk_weights.csv");
            List<Patient> patients = loader.loadPatients(dataDir + "patients_project.csv");

            RuleEngine engine = new RuleEngine();
            MLClient mlClient = new MLClient("http://127.0.0.1:8000/predict");

            System.out.println("\n--- Testing Combined (Rule Engine + Python ML API) Prediction ---");
            int sampleCount = Math.min(5, patients.size());
            for (int i = 0; i < sampleCount; i++) {
                Patient p = patients.get(i);
                String metabolism = engine.getMeaning(genotypeMap, "CYP2C9", p.getCyp2c9());
                String sensitivity = engine.getMeaning(genotypeMap, "VKORC1", p.getVkorc1());

                int f2 = RiskCalculator.calculateF2(weightMap, metabolism, sensitivity);
                int f3 = RiskCalculator.calculateF3(metabolism, sensitivity);
                String ruleRisk = RiskCalculator.classifyRisk(f2, f3);

                // Encode features & Query Python ML API
                Map<String, Object> featureMap = MLFeatureEncoder.createFeatureMap(p, metabolism, sensitivity);
                MLClient.MLResult mlRes = mlClient.predict(featureMap);

                String mlRisk = mlRes.getRiskLevel();
                String combinedRisk = RiskCalculator.calculateCombinedRisk(ruleRisk, mlRisk);
                String status = RiskCalculator.getConsensusStatus(ruleRisk, mlRisk);

                System.out.println("\nPatient: " + p.getPatientId() + " (" + p.getPatientName() + ", " + p.getAge() + "yo " + p.getGender() + ", " + p.getWeight() + "kg)");
                System.out.println("  Genotypes: CYP2C9=" + p.getCyp2c9() + " (" + metabolism + "), VKORC1=" + p.getVkorc1() + " (" + sensitivity + ")");
                System.out.println("  [Rule Engine] Risk: " + ruleRisk + " (Score: " + f2 + ")");
                System.out.println("  [Python ML]   Risk: " + mlRisk + " | Probabilities: " + mlRes.getProbabilities());
                System.out.println("  [COMBINED]    Final Risk: " + combinedRisk + " | Agreement: " + status);
            }

            System.out.println("\nTotal Patients Successfully Processed: " + patients.size());
        } catch (Exception e) {
            System.err.println("Error executing Main test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}



