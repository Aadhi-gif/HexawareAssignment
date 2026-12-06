
// VehicleRentalSystem.java
enum VehicleType {
    CAR(1500),
    BIKE(500),
    VAN(2500);

    private double dailyRate;

    VehicleType(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public double getDailyRate() {
        return dailyRate;
    }
}

// 2. Insurable Interface
interface Insurable {
    double insuranceCost();
}

// 3. Abstract Vehicle Class
abstract class Vehicle {

    private String registrationNumber;
    private VehicleType type;

    Vehicle(String registrationNumber, VehicleType type) {

        if (registrationNumber == null ||
            !registrationNumber.matches("[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}")) {
            throw new IllegalArgumentException(
                "Invalid Registration Number");
        }

        this.registrationNumber = registrationNumber;
        this.type = type;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getType() {
        return type;
    }

    public double getDailyRate() {
        return type.getDailyRate();
    }

    // Abstract method
    abstract double lateFee(int days);

    abstract String getVehicleName();
}

// 4. Car Class
class Car extends Vehicle implements Insurable {

    Car(String registrationNumber) {
        super(registrationNumber, VehicleType.CAR);
    }

    @Override
    double lateFee(int days) {
        return days * 200;
    }

    @Override
    String getVehicleName() {
        return "Car";
    }

    @Override
    public double insuranceCost() {
        return 500;
    }
}

// 5. Bike Class
class Bike extends Vehicle {

    Bike(String registrationNumber) {
        super(registrationNumber, VehicleType.BIKE);
    }

    @Override
    double lateFee(int days) {
        return days * 100;
    }

    @Override
    String getVehicleName() {
        return "Bike";
    }
}

// 6. Van Class
class Van extends Vehicle implements Insurable {

    Van(String registrationNumber) {
        super(registrationNumber, VehicleType.VAN);
    }

    @Override
    double lateFee(int days) {
        return days * 300;
    }

    @Override
    String getVehicleName() {
        return "Van";
    }

    @Override
    public double insuranceCost() {
        return 1000;
    }
}

// 7. Customer Class
class Customer {

    private String name;
    private String customerId;

    Customer(String name, String customerId) {
        this.name = name;
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public String getCustomerId() {
        return customerId;
    }
}

// 8. Rental Class (Composition)
class Rental {

    private Vehicle vehicle;
    private Customer customer;
    private int daysUsed;
    private int lateDays;

    Rental(Vehicle vehicle, Customer customer,
           int daysUsed, int lateDays) {

        if (daysUsed <= 0 || lateDays < 0) {
            throw new IllegalArgumentException(
                "Invalid rental days");
        }

        this.vehicle = vehicle;
        this.customer = customer;
        this.daysUsed = daysUsed;
        this.lateDays = lateDays;
    }

    public double calculateAmount() {

        double rent =
            vehicle.getDailyRate() * daysUsed;

        double lateCharge =
            vehicle.lateFee(lateDays);

        double insurance = 0;

        if (vehicle instanceof Insurable) {
            insurance =
                ((Insurable) vehicle).insuranceCost();
        }

        return rent + lateCharge + insurance;
    }

    public void displayBill() {

        System.out.println("\n----- RENTAL BILL -----");

        System.out.println("Customer: "
                + customer.getName());

        System.out.println("Customer ID: "
                + customer.getCustomerId());

        System.out.println("Vehicle: "
                + vehicle.getVehicleName());

        System.out.println("Registration: "
                + vehicle.getRegistrationNumber());

        System.out.println("Daily Rate: "
                + vehicle.getDailyRate());

        System.out.println("Days Used: "
                + daysUsed);

        System.out.println("Late Fee: "
                + vehicle.lateFee(lateDays));

        System.out.println("Total Amount: "
                + calculateAmount());
    }
}

// 9. Rental Service Class
class RentalService {

    public void processRental(Rental rental) {
        rental.displayBill();
    }
}

// Main Class
public class VehicleRentalSystem {

    public static void main(String[] args) {

        // Creating customer
        Customer customer =
            new Customer("Arun", "C101");

        // Creating vehicles
        Vehicle car =
            new Car("TN01AB1234");

        Vehicle bike =
            new Bike("TN02CD5678");

        Vehicle van =
            new Van("TN03EF9012");

        // Creating rentals
        Rental rental1 =
            new Rental(car, customer, 5, 2);

        Rental rental2 =
            new Rental(bike, customer, 3, 1);

        Rental rental3 =
            new Rental(van, customer, 4, 2);

        // Rental service
        RentalService service =
            new RentalService();

        service.processRental(rental1);
        service.processRental(rental2);
        service.processRental(rental3);
    }
}
