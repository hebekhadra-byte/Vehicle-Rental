package vehiclerental;
public abstract class Vehicle implements Rentable {
    private String registrationNumber;
    private String brand;
    private String model;
    private int year;
    private double dailyRate;
    private VehicleStatus status;
    private FuelType fuelType;
    public Vehicle(String registrationNumber, String brand, String model, int year, double dailyRate, FuelType fuelType) {
        this.registrationNumber = registrationNumber;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.dailyRate = dailyRate;
        this.fuelType = fuelType;
        this.status = VehicleStatus.AVAILABLE;
    }
    public String getRegistrationNumber() {
        return registrationNumber;
    }
    public String getBrand() {
        return brand;
    }
    public String getModel() {
        return model;
    }
    public int getYear() {
        return year;
    }
    public double getDailyRate() {
        return dailyRate;
    }
    public void setDailyRate(double rate) {
        this.dailyRate = rate;
    }
    public VehicleStatus getStatus() {
        return status;
    }
    public void setStatus(VehicleStatus status) {
        this.status = status;
    }
    public FuelType getFuelType() {
        return fuelType;
    }
    @Override
    public void rent() {
        if (getStatus() == VehicleStatus.AVAILABLE) {
            this.status = VehicleStatus.RENTED;
        } else {
            throw new IllegalStateException("Vehicle is not available for rent");
        }
    }
    @Override
    public void returnVehicle() {
        if (getStatus() == VehicleStatus.RENTED) {
            this.status = VehicleStatus.AVAILABLE;
        } else {
            throw new IllegalStateException("Can't return a vehicle that is not currently rented");
        }
    }
    @Override
    public boolean isAvailable() {
        return (getStatus() == VehicleStatus.AVAILABLE);
    }
    public String displayInfo() {
        return "Registration number is " + getRegistrationNumber() + " and brand is " + getBrand() + " and model is " + getModel() + " and year is " + getYear() + " and daily rate is " + getDailyRate() + " and status is " + getStatus() + " and fuel type is " + getFuelType();
    }
    @Override
    public abstract double calculateRentalCost(int days);
}