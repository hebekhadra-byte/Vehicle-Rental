package vehiclerental;
public interface Rentable {
    public void rent();
    public void returnVehicle();
    public boolean isAvailable();
    public double calculateRentalCost(int days);
}
