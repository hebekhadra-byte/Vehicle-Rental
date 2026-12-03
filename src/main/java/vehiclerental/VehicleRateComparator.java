package vehiclerental;

import java.util.Comparator;

public class VehicleRateComparator implements Comparator<Vehicle> {

    @Override
    public int compare(Vehicle v1, Vehicle v2) {
        return Double.compare(v1.getDailyRate(), v2.getDailyRate());
    }
}
