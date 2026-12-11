package lab1;

public class PrescriptionMedicine extends Medicine {
    private String prescriptionNumber;
    private String doctorName;
    private int maxDailyDoseMg;

    public PrescriptionMedicine(String productName,
                                String manufacturer,
                                double price,
                                String activeIngredient,
                                String dosageForm,
                                int shelfLifeMonths,
                                int stockQuantity,
                                String prescriptionNumber,
                                String doctorName,
                                int maxDailyDoseMg) {

        super(productName,
                manufacturer,
                price,
                activeIngredient,
                dosageForm,
                shelfLifeMonths,
                stockQuantity);

        setPrescriptionNumber(prescriptionNumber);
        setDoctorName(doctorName);
        setMaxDailyDoseMg(maxDailyDoseMg);
    }

    @Override
    public String getInfo() {
        return super.getInfo() +
                ", номер рецепта: " + prescriptionNumber +
                ", врач: " + doctorName +
                ", максимальная доза: " + maxDailyDoseMg + " мг.";
    }

    public boolean verifyPrescription(String enteredNumber) {
        if (enteredNumber == null || enteredNumber.isBlank()) {
            return false;
        }

        return prescriptionNumber.equals(enteredNumber);
    }

    public boolean checkDailyDose(int dosePerIntakeMg, int intakesPerDay) {
        if (dosePerIntakeMg <= 0 || intakesPerDay <= 0) {
            throw new IllegalArgumentException(
                    "Доза и количество приёмов должны быть больше 0."
            );
        }

        int dailyDose = dosePerIntakeMg * intakesPerDay;

        return dailyDose <= maxDailyDoseMg;
    }

    public void updatePrescriptionData(String newPrescriptionNumber,
                                       String newDoctorName) {
        setPrescriptionNumber(newPrescriptionNumber);
        setDoctorName(newDoctorName);
    }

    public String getPrescriptionNumber() {
        return prescriptionNumber;
    }

    public void setPrescriptionNumber(String prescriptionNumber) {
        if (prescriptionNumber == null || prescriptionNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Номер рецепта не может быть пустым."
            );
        }

        this.prescriptionNumber = prescriptionNumber;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        if (doctorName == null || doctorName.isBlank()) {
            throw new IllegalArgumentException(
                    "Имя врача не может быть пустым."
            );
        }

        this.doctorName = doctorName;
    }

    public int getMaxDailyDoseMg() {
        return maxDailyDoseMg;
    }

    public void setMaxDailyDoseMg(int maxDailyDoseMg) {
        if (maxDailyDoseMg <= 0) {
            throw new IllegalArgumentException(
                    "Максимальная доза должна быть больше 0."
            );
        }

        this.maxDailyDoseMg = maxDailyDoseMg;
    }
}