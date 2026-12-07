import java.util.*;

public class Patient {
    private String patientId;
    private String patientName;
    private int age;
    private String gender;
    private double weight;
    private String drug;
    private String dnaSeq;
    private Map<String, String> genotypes;

    public Patient(String patientId, String patientName, int age, String gender, double weight, String drug, String cyp2c9, String vkorc1) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.drug = drug;
        this.dnaSeq = "";
        this.genotypes = new HashMap<>();
        if (cyp2c9 != null) this.genotypes.put("CYP2C9", cyp2c9);
        if (vkorc1 != null) this.genotypes.put("VKORC1", vkorc1);
    }

    public Patient(String patientId, String dnaSeq) {
        this.patientId = patientId;
        this.patientName = "Synthetic Patient";
        this.age = 50;
        this.gender = "Unknown";
        this.weight = 70.0;
        this.drug = "Warfarin";
        this.dnaSeq = dnaSeq != null ? dnaSeq : "";
        this.genotypes = new HashMap<>();
    }

    // Getters and setters
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getDrug() { return drug; }
    public void setDrug(String drug) { this.drug = drug; }

    public String getDnaSeq() { return dnaSeq; }
    public void setDnaSeq(String dnaSeq) { this.dnaSeq = dnaSeq; }

    public Map<String, String> getGenotypes() { return genotypes; }
    public void setGenotypes(Map<String, String> genotypes) { this.genotypes = genotypes; }

    public String getCyp2c9() { return genotypes.getOrDefault("CYP2C9", getFallback("CYP2C9")); }
    public String getVkorc1() { return genotypes.getOrDefault("VKORC1", getFallback("VKORC1")); }

    public String getGenotype(String gene) {
        return genotypes.getOrDefault(gene, getFallback(gene));
    }

    private String getFallback(String gene) {
        return gene.equalsIgnoreCase("CYP2C9") ? "*1/*1" : "G/G";
    }

    @Override
    public String toString() {
        return "Patient{id='" + patientId + "', name='" + patientName + "', age=" + age + ", gender='" + gender + "', weight=" + weight + ", drug='" + drug + "', cyp2c9='" + getCyp2c9() + "', vkorc1='" + getVkorc1() + "'}";
    }
}


