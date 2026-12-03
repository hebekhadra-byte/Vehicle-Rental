package vehiclerental;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collection;
public class VehicleRentalManager {
    private ArrayList<Vehicle> vehicles;
    private HashMap<String, Customer> customers;
    private ArrayList<Rental> rentals;
    public VehicleRentalManager() {
        this.vehicles = new ArrayList<Vehicle>();
        this.customers = new HashMap<String, Customer>();
        this.rentals = new ArrayList<Rental>();
    }
    public boolean addVehicle(Vehicle vehicle) {
        for(Vehicle v : vehicles) {
            if (v.getRegistrationNumber().equals(vehicle.getRegistrationNumber())) {
                return false;
            }
        }
            vehicles.add(vehicle);
            return true;
    }
    public boolean removeVehicle(String registrationNumber) {
        int i = 0;
        for (Vehicle v : vehicles){
            if (v.getRegistrationNumber().equals(registrationNumber)) {
                break;
            } else {
                i += 1;
            }
        }
        if (i == vehicles.size()) {
            return false;
        } else {
            vehicles.remove(i);
            return true;
        }
    }
    public Vehicle searchVehicle(String registrationNumber) {
        int i = 0;
        for (Vehicle v : vehicles) {
            if (v.getRegistrationNumber().equals(registrationNumber)) {
                break;
            } else {
                i += 1;
            }
        }
        if (i != vehicles.size()) {
            return vehicles.get(i);
        } else {
            return null;
        }
    }
    public ArrayList<Vehicle> listAvailableVehicles() {
        ArrayList<Vehicle> availableVehicles = new ArrayList<Vehicle>();
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                availableVehicles.add(v);
            }
        }
        return availableVehicles;
    }
    public boolean addCustomer(Customer customer) {
        if (customers.containsKey(customer.getId())) {
            return false;
        } else {
            customers.put(customer.getId(), customer);
            return true;
        }
    }
    public Customer searchCustomer(String customerId) {
        if (customers.containsKey(customerId)) {
            return customers.get(customerId);
        } else {
            return null;
        }
    }
    public boolean createRental(Rental rental) {
        for (Rental r : rentals) {
            if (r.getRentalId().equals(rental.getRentalId())) {
                return false;
            }
        }
        if (searchVehicle(rental.getVehicle().getRegistrationNumber()) == (rental.getVehicle())) {
            if (searchCustomer(rental.getCustomer().getId()) == (rental.getCustomer())) {
                if (rental.getVehicle().isAvailable() != true) {
                    return false;
                } else {
                    rental.getVehicle().rent();
                    rentals.add(rental);
                    return true;
                }
        
            } else {
                return false;
            }
        } else {
            return false;
        }
        
    }
    public boolean closeRental(String rentalId) {
        boolean B = false;
        int i = 0;
        for (Rental r : rentals) {
            if (r.getRentalId().equals(rentalId)) {
                if (r.getStatus() != RentalStatus.ACTIVE) {
                    return false;
                }
                B = true;
                break;
            } else {
                i += 1;
            }
        }
        if (B == false) {
            return false;
        }
        rentals.get(i).closeRental();
        return true;
        
        
    }
    public ArrayList<Rental> getActiveRentals() {
        ArrayList<Rental> activeRentals = new ArrayList<Rental>();
        for (Rental r : rentals) {
            if (r.getStatus() == RentalStatus.ACTIVE) {
                activeRentals.add(r);
            }
        }
        return activeRentals;
    }
    public void sortVehiclesByDailyRate() {
        VehicleRateComparator comparator = new VehicleRateComparator();
        vehicles.sort(comparator);
    }
    public void sortVehiclesByBrand() {
        VehicleBrandComparator comparator = new VehicleBrandComparator();
        vehicles.sort(comparator);
    }
    public ArrayList<Vehicle> getAllVehicles() {
        return vehicles;
    }
    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }
    public ArrayList<Rental> getAllRentals() {
        return rentals;
    }
}