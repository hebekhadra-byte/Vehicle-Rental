package vehiclerental;
public class Motorcycle extends Vehicle implements Insurable {
    private boolean hasHelmetIncluded;
    private int engineCapacity;
    public Motorcycle(String registrationNumber, String brand, String model, int year, double dailyRate, FuelType fuelType, boolean hasHelmetIncluded, int engineCapacity) {
        super(registrationNumber,brand,model,year,dailyRate,fuelType);
        this.hasHelmetIncluded = hasHelmetIncluded;
        this.engineCapacity = engineCapacity;
    }
    public boolean isHelmetIncluded() {
        return hasHelmetIncluded;
    }
    public int getEngineCapacity() {
        return engineCapacity;
    }
    @Override
    public double calculateRentalCost(int days) {
        if (days < 1) {
            throw new IllegalArgumentException("Days must be at least 1");
        }
        return (super.getDailyRate() + calculateInsurance()) * days;
    }
    @Override
    public double calculateInsurance() {
        return 5;
    }
    @Override
    public String displayInfo() {
        return super.displayInfo() + " and engine capacity is " + getEngineCapacity() + " and it has helmet included ? " + isHelmetIncluded();
    }
}
