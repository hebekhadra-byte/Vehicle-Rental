package vehiclerental;
public class Customer extends Person {
    private String drivingLicenseNumber;
    private int loyaltyPoints;
    public Customer(String id, String fullName, String phone, String email, String drivingLicenseNumber) {
        super(id,fullName,phone,email);
        this.drivingLicenseNumber = drivingLicenseNumber;
    }
    public String getDrivingLicenseNumber() {
        return drivingLicenseNumber;
    }
    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }
    public void addLoyaltyPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        this.loyaltyPoints += points;
    }
    @Override
    public String displayInfo() {
        return super.displayInfo() + " and driving license number is " + getDrivingLicenseNumber() + " and loyalty points is " + getLoyaltyPoints();
    }
}
