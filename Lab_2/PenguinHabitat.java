public class PenguinHabitat implements Prototype<PenguinHabitat> {
    private String region;
    private int temperatureCelsius;
    private int iceAreaSquareMeters;

    public PenguinHabitat(String region,
                          int temperatureCelsius,
                          int iceAreaSquareMeters) {
        setRegion(region);
        setTemperatureCelsius(temperatureCelsius);
        setIceAreaSquareMeters(iceAreaSquareMeters);
    }

    private PenguinHabitat(PenguinHabitat original) {
        this(original.region,
                original.temperatureCelsius,
                original.iceAreaSquareMeters);
    }

    @Override
    public PenguinHabitat copy() {
        return new PenguinHabitat(this);
    }

    public void changeTemperature(int differenceCelsius) {
        setTemperatureCelsius(Math.addExact(temperatureCelsius, differenceCelsius));
    }

    public void expandIceArea(int additionalSquareMeters) {
        if (additionalSquareMeters <= 0) {
            throw new IllegalArgumentException(
                    "Площадь увеличения должна быть больше 0"
            );
        }

        setIceAreaSquareMeters(
                Math.addExact(iceAreaSquareMeters, additionalSquareMeters)
        );
    }

    public boolean canSupportColony(int penguinCount) {
        if (penguinCount <= 0) {
            throw new IllegalArgumentException(
                    "Количество пингвинов должно быть больше 0"
            );
        }

        return temperatureCelsius >= -60
                && temperatureCelsius <= 5
                && (long) iceAreaSquareMeters >= (long) penguinCount * 5;
    }

    public String getInfo() {
        return "Регион: " + region
                + ", температура: " + temperatureCelsius + " °C"
                + ", площадь льда: " + iceAreaSquareMeters + " кв. м";
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException(
                    "Название региона не может быть пустым"
            );
        }

        this.region = region;
    }

    public int getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(int temperatureCelsius) {
        if (temperatureCelsius < -80 || temperatureCelsius > 20) {
            throw new IllegalArgumentException(
                    "Температура должна находиться в диапазоне от -80 до 20 °C"
            );
        }

        this.temperatureCelsius = temperatureCelsius;
    }

    public int getIceAreaSquareMeters() {
        return iceAreaSquareMeters;
    }

    public void setIceAreaSquareMeters(int iceAreaSquareMeters) {
        if (iceAreaSquareMeters <= 0) {
            throw new IllegalArgumentException(
                    "Площадь льда должна быть больше 0"
            );
        }

        this.iceAreaSquareMeters = iceAreaSquareMeters;
    }
}
