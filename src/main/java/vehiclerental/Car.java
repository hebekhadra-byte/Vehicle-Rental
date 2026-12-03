package vehiclerental;
public class Car extends Vehicle implements Insurable {
    private int numberOfDoors;
    private boolean airConditioning;
    public Car(String registrationNumber, String brand, String model, int year, double dailyRate, FuelType fuelType, int numberOfDoors, boolean airConditioning) {
        super(registrationNumber,brand,model,year,dailyRate,fuelType);
        this.airConditioning = airConditioning;
        this.numberOfDoors = numberOfDoors;
    }
    public int getNumberOfDoors() {
        return numberOfDoors;
    }
    public boolean hasAirConditioning() {
        return airConditioning;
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
        return 10;
    }
    @Override
    public String displayInfo() {
        return super.displayInfo() + " and number of doors " +  getNumberOfDoors() + " and is the car has air conditioning ? " + hasAirConditioning();
    }
}
