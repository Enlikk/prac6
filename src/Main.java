import java.util.*;
import java.util.concurrent.*;


public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);


        System.out.println("=== TRAVEL BOOKING SYSTEM ===");

        TravelBookingContext context = new TravelBookingContext();

        System.out.println("Choose transport:");
        System.out.println("1 - Airplane");
        System.out.println("2 - Train");
        System.out.println("3 - Bus");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                context.setStrategy(new AirplaneStrategy());
                break;
            case "2":
                context.setStrategy(new TrainStrategy());
                break;
            case "3":
                context.setStrategy(new BusStrategy());
                break;
            default:
                System.out.println("Invalid transport type!");
                return;
        }

        try {
            System.out.print("Distance (km): ");
            double distance = Double.parseDouble(scanner.nextLine());

            System.out.print("Passengers count: ");
            int passengers = Integer.parseInt(scanner.nextLine());

            System.out.print("Business class? (yes/no): ");
            boolean business = scanner.nextLine().equalsIgnoreCase("yes");

            System.out.print("Child discount? (yes/no): ");
            boolean childDiscount = scanner.nextLine().equalsIgnoreCase("yes");

            System.out.print("Extra baggage? (yes/no): ");
            boolean baggage = scanner.nextLine().equalsIgnoreCase("yes");

            TravelRequest request = new TravelRequest(
                    distance, passengers, business, childDiscount, baggage
            );

            double total = context.calculateCost(request);
            System.out.println("Total trip cost: " + total);

        } catch (Exception e) {
            System.out.println("Invalid input data!");
        }

        // OBSERVER — STOCK EXCHANGE SYSTEM
        System.out.println("\n=== STOCK EXCHANGE SYSTEM ===");

        StockExchange exchange = new StockExchange();

        Trader trader = new Trader("Alice");
        TradingRobot robot = new TradingRobot("Robot-1", 100);
        EmailNotifier email = new EmailNotifier("investor@mail.com");

        exchange.subscribe("AAPL", trader);
        exchange.subscribe("AAPL", robot);
        exchange.subscribe("TSLA", email);

        exchange.updatePrice("AAPL", 90);
        exchange.updatePrice("AAPL", 150);
        exchange.updatePrice("TSLA", 300);

        exchange.unsubscribe("AAPL", trader);

        exchange.updatePrice("AAPL", 200);

        exchange.printReport();
    }
}

interface CostCalculationStrategy {
    double calculate(TravelRequest request);
}

class TravelRequest {
    double distance;
    int passengers;
    boolean businessClass;
    boolean childDiscount;
    boolean extraBaggage;

    public TravelRequest(double distance, int passengers,
                         boolean businessClass,
                         boolean childDiscount,
                         boolean extraBaggage) {

        if (distance <= 0 || passengers <= 0)
            throw new IllegalArgumentException();

        this.distance = distance;
        this.passengers = passengers;
        this.businessClass = businessClass;
        this.childDiscount = childDiscount;
        this.extraBaggage = extraBaggage;
    }
}

class AirplaneStrategy implements CostCalculationStrategy {

    public double calculate(TravelRequest r) {

        double base = r.distance * 0.5;

        if (r.businessClass)
            base *= 2;

        if (r.extraBaggage)
            base += 50;

        if (r.childDiscount)
            base *= 0.8;

        return base * r.passengers + 100; // airport tax
    }
}

class TrainStrategy implements CostCalculationStrategy {

    public double calculate(TravelRequest r) {

        double base = r.distance * 0.2;

        if (r.businessClass)
            base *= 1.5;

        if (r.childDiscount)
            base *= 0.9;

        return base * r.passengers;
    }
}

class BusStrategy implements CostCalculationStrategy {

    public double calculate(TravelRequest r) {

        double base = r.distance * 0.1;

        if (r.childDiscount)
            base *= 0.85;

        return base * r.passengers;
    }
}

class TravelBookingContext {

    private CostCalculationStrategy strategy;

    public void setStrategy(CostCalculationStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculateCost(TravelRequest request) {
        if (strategy == null)
            throw new IllegalStateException("Strategy not selected!");

        return strategy.calculate(request);
    }
}


interface StockObserver {
    void update(String stock, double price);
    String getName();
}

class StockExchange {

    private Map<String, List<StockObserver>> subscribers = new HashMap<>();
    private Map<String, Integer> notificationCount = new HashMap<>();

    public void subscribe(String stock, StockObserver observer) {
        subscribers.computeIfAbsent(stock, k -> new ArrayList<>()).add(observer);
        System.out.println(observer.getName() + " subscribed to " + stock);
    }

    public void unsubscribe(String stock, StockObserver observer) {
        if (subscribers.containsKey(stock)) {
            subscribers.get(stock).remove(observer);
            System.out.println(observer.getName() + " unsubscribed from " + stock);
        }
    }

    public void updatePrice(String stock, double price) {

        System.out.println("\nPrice update: " + stock + " = " + price);

        if (!subscribers.containsKey(stock))
            return;

        for (StockObserver observer : subscribers.get(stock)) {
            observer.update(stock, price);
            notificationCount.put(observer.getName(),
                    notificationCount.getOrDefault(observer.getName(), 0) + 1);
        }
    }

    public void printReport() {
        System.out.println("\n=== Notification Report ===");
        for (String name : notificationCount.keySet()) {
            System.out.println(name + " received "
                    + notificationCount.get(name) + " notifications");
        }
    }
}


class Trader implements StockObserver {

    private String name;

    public Trader(String name) {
        this.name = name;
    }

    public void update(String stock, double price) {
        System.out.println("Trader " + name + " sees " + stock + " = " + price);
    }

    public String getName() {
        return "Trader " + name;
    }
}

class TradingRobot implements StockObserver {

    private String name;
    private double threshold;

    public TradingRobot(String name, double threshold) {
        this.name = name;
        this.threshold = threshold;
    }

    public void update(String stock, double price) {

        if (price < threshold) {
            System.out.println("Robot " + name + " BUY " + stock);
        } else {
            System.out.println("Robot " + name + " SELL " + stock);
        }
    }

    public String getName() {
        return "Robot " + name;
    }
}

class EmailNotifier implements StockObserver {

    private String email;

    public EmailNotifier(String email) {
        this.email = email;
    }

    public void update(String stock, double price) {
        System.out.println("Email sent to " + email +
                ": " + stock + " = " + price);
    }

    public String getName() {
        return "Email " + email;
    }
}