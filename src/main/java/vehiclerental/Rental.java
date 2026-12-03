package vehiclerental;
import java.time.LocalDate;
public class Rental {
    private String rentalId;
    private LocalDate startDate;
    private LocalDate endDate;
    private int numberOfDays;
    private RentalStatus status;
    private double totalCost;
    private Customer customer;
    private Vehicle vehicle;
    public Rental(String rentalId, Customer customer, Vehicle vehicle, LocalDate startDate, int numberOfDays) {

        if (rentalId == null || rentalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Rental ID cannot be empty");
        }

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }

        if (numberOfDays < 1) {
            throw new IllegalArgumentException("Number of days must be at least 1");
        }

        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.startDate = startDate;
        this.numberOfDays = numberOfDays;

        this.endDate = startDate.plusDays(numberOfDays);
        this.status = RentalStatus.ACTIVE;
        this.totalCost = vehicle.calculateRentalCost(numberOfDays);
    }
    public String getRentalId() {
        return rentalId;
    }
    public Customer getCustomer() {
        return customer;
    }
    public Vehicle getVehicle() {
        return vehicle;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public int getNumberOfDays() {
        return numberOfDays;
    }
    public RentalStatus getStatus() {
        return status;
    }
    public double getTotalCost() {
        return totalCost;
    }
    public void closeRental() {
        if (status == RentalStatus.ACTIVE) {
            vehicle.returnVehicle();
            status = RentalStatus.COMPLETED;
        }
    }
    public double calculateTotalCost() {
        return vehicle.calculateRentalCost(numberOfDays);
    }
    public String displayRentalDetails() {
        return "Rental ID : " + getRentalId()
                + "\nCustomer : " + customer.displayInfo()
                + "\nVehicle : " + vehicle.displayInfo()
                + "\nStart Date : " + getStartDate()
                + "\nEnd Date : " + getEndDate()
                + "\nNumber Of Days : " + getNumberOfDays()
                + "\nRental Status " + getStatus()
                + "\nTotal Cost : " + this.totalCost;
        
    }
    
}
