import java.util.*;
import java.io.*;
import java.nio.file.*;

public class CSVLoader {
    private static final String DATA_DIR = "data/";

    public Map<String, String> loadGenotypeRules(String filePath) throws Exception {
        Map<String, String> genotypeMap = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        try {
            br.readLine(); // skip header
            String line;
            int lineNum = 2;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    String[] values = line.split(",");
                    if (values.length >= 3) {
                        String gene = values[0].trim();
                        String genotype = values[1].trim();
                        String meaning = values[2].trim();
                        genotypeMap.put(gene + "_" + genotype, meaning);
                    } else {
                        System.err.println("Warning: Skipping malformed line " + lineNum + " in " + filePath + ": " + line);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNum + " in " + filePath + ": " + e.getMessage());
                }
                lineNum++;
            }
        } finally {
            br.close();
        }
        System.out.println("Loaded " + genotypeMap.size() + " genotype rules from " + filePath);
        return genotypeMap;
    }

    public Map<String, Integer> loadRiskWeights(String filePath) throws Exception {
        Map<String, Integer> weightMap = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        try {
            br.readLine(); // skip header
            String line;
            int lineNum = 2;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    String[] values = line.split(",");
                    if (values.length >= 2) {
                        String factor = values[0].trim();
                        int points = Integer.parseInt(values[1].trim());
                        weightMap.put(factor, points);
                    } else {
                        System.err.println("Warning: Skipping malformed line " + lineNum + " in " + filePath + ": " + line);
                    }
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("Error parsing line " + lineNum + " in " + filePath + ": " + e.getMessage());
                }
                lineNum++;
            }
        } finally {
            br.close();
        }
        System.out.println("Loaded " + weightMap.size() + " risk weights from " + filePath);
        return weightMap;
    }

    public Map<String, Map<String, String>> loadGeneMarkers(String filePath) throws Exception {
        Map<String, Map<String, String>> geneMarkers = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        try {
            br.readLine(); // skip header
            String line;
            int lineNum = 2;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    String[] values = line.split(",");
                    if (values.length >= 3) {
                        String gene = values[0].trim();
                        String marker = values[1].trim();
                        String genotype = values[2].trim();
                        geneMarkers.computeIfAbsent(gene, k -> new HashMap<>()).put(marker, genotype);
                    } else {
                        System.err.println("Warning: Skipping malformed line " + lineNum + " in " + filePath + ": " + line);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNum + " in " + filePath + ": " + e.getMessage());
                }
                lineNum++;
            }
        } finally {
            br.close();
        }
        System.out.println("Loaded gene markers for " + geneMarkers.size() + " genes from " + filePath);
        return geneMarkers;
    }

    public List<Patient> loadPatients(String filePath) throws Exception {
        List<Patient> patients = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        try {
            br.readLine(); // skip header
            String line;
            int lineNum = 2;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    String[] values = line.split(",");
                    if (values.length >= 8) {
                        String patientId = values[0].trim();
                        String patientName = values[1].trim();
                        int age = Integer.parseInt(values[2].trim());
                        String gender = values[3].trim();
                        double weight = Double.parseDouble(values[4].trim());
                        String drug = values[5].trim();
                        String cyp2c9 = values[6].trim();
                        String vkorc1 = values[7].trim();

                        Patient p = new Patient(patientId, patientName, age, gender, weight, drug, cyp2c9, vkorc1);
                        patients.add(p);
                    } else if (values.length >= 3) {
                        String patientId = values[0].trim();
                        String cyp2c9 = values[1].trim();
                        String vkorc1 = values[2].trim();
                        Patient p = new Patient(patientId, "Synthetic Patient", 50, "Unknown", 70.0, "Warfarin", cyp2c9, vkorc1);
                        patients.add(p);
                    } else {
                        System.err.println("Warning: Skipping malformed line " + lineNum + " in " + filePath + ": " + line);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNum + " in " + filePath + ": " + e.getMessage());
                }
                lineNum++;
            }
        } finally {
            br.close();
        }
        System.out.println("Loaded " + patients.size() + " patients from " + filePath);
        return patients;
    }
}

