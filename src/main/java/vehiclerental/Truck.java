package vehiclerental;
public class Truck extends Vehicle implements Insurable {
    private double loadCapacity;
    private double pricePerExtraKg;
    public Truck(String registrationNumber, String brand, String model, int year, double dailyRate, FuelType fuelType, double loadCapacity, double pricePerExtraKg) {
        super(registrationNumber,brand,model,year,dailyRate,fuelType);
        this.loadCapacity = loadCapacity;
        this.pricePerExtraKg = pricePerExtraKg;
    }
    public double getLoadCapacity() {
        return loadCapacity;
    }
    public double getPricePerExtraKg() {
        return pricePerExtraKg;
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
        return 20;
    }
    @Override
    public String displayInfo() {
        return super.displayInfo() + " and load capacity is " + getLoadCapacity() + " and the price per extra kg is " + getPricePerExtraKg();
    }
}
