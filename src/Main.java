import java.util.*;

abstract class Human {
    private final String name;
    public Human(String name) { this.name = name; }
    public String getName() { return name; }
    @Override public String toString() { return name; }
}
class Regular extends Human { public Regular(String name) { super(name); } }
class Firefighter extends Human { public Firefighter(String name) { super(name); } }
class Policeman extends Human { public Policeman(String name) { super(name); } }

abstract class Vehicle<T extends Human> {
    private final int capacity;
    private final List<T> passengers = new ArrayList<>();
    public Vehicle(int capacity) { this.capacity = capacity; }
    public int getCapacity() { return capacity; }
    public int getOccupiedCount() { return passengers.size(); }
    public void board(T passenger) {
        if (passengers.size() >= capacity)
            throw new IllegalStateException("Немає вільних місць у транспорті!");
        if (!canCarry(passenger))
            throw new IllegalArgumentException("Цей транспорт не може перевозити пасажира такого типу!");
        passengers.add(passenger);
    }
    public void dropOff(T passenger) {
        if (!passengers.remove(passenger))
            throw new IllegalArgumentException("Такого пасажира немає у транспорті!");
    }
    protected abstract boolean canCarry(T passenger);
    public List<T> getPassengers() { return Collections.unmodifiableList(passengers); }
}

class Marshrutka<T extends Human> extends Vehicle<T> {
    public Marshrutka(int capacity) { super(capacity); }
    @Override protected boolean canCarry(T p) { return true; }
    @Override public String toString() { return "Маршрутка (" + getOccupiedCount() + "/" + getCapacity() + ")"; }
}
class Taxi<T extends Human> extends Vehicle<T> {
    public Taxi(int capacity) { super(capacity); }
    @Override protected boolean canCarry(T p) { return true; }
    @Override public String toString() { return "Таксі (" + getOccupiedCount() + "/" + getCapacity() + ")"; }
}
class FireTruck extends Vehicle<Firefighter> {
    public FireTruck(int capacity) { super(capacity); }
    @Override protected boolean canCarry(Firefighter p) { return true; }
    @Override public String toString() { return "Пожежна машина (" + getOccupiedCount() + "/" + getCapacity() + ")"; }
}
class Lamborghini extends Vehicle<Human> {
    public Lamborghini(int capacity) { super(capacity); }
    @Override protected boolean canCarry(Human p) { return true; }
    @Override public String toString() { return "Lamborghini (" + getOccupiedCount() + "/" + getCapacity() + ")"; }
}
class Lanos extends Vehicle<Policeman> {
    public Lanos(int capacity) { super(capacity); }
    @Override protected boolean canCarry(Policeman p) { return true; }
    @Override public String toString() { return "Ланос (" + getOccupiedCount() + "/" + getCapacity() + ")"; }
}

class Road {
    private final List<Vehicle<? extends Human>> carsInRoad = new ArrayList<>();
    public void addCarToRoad(Vehicle<? extends Human> car) { carsInRoad.add(car); }
    public int getCountOfHumans() {
        int count = 0;
        for (Vehicle<? extends Human> v : carsInRoad) count += v.getOccupiedCount();
        return count;
    }
}

public class Main {
    public static void main(String[] args) {
        runDemo();
        runTests();
    }

    private static void runDemo() {
        System.out.println("=== ДЕМОНСТРАЦІЯ ===");
        Marshrutka<Human> marshrutka = new Marshrutka<>(15);
        for (int i = 1; i <= 10; i++) marshrutka.board(new Regular("Пасажир " + i));
        Taxi<Human> taxi = new Taxi<>(2);
        taxi.board(new Regular("Олег"));
        taxi.board(new Policeman("Іван"));
        Lamborghini lambo = new Lamborghini(2);
        lambo.board(new Regular("Артем"));
        lambo.board(new Regular("Маргарита"));
        FireTruck ft = new FireTruck(3);
        ft.board(new Firefighter("Дмитро"));
        ft.board(new Firefighter("Олександр"));
        ft.board(new Firefighter("Ілля"));
        Lanos lanos = new Lanos(4);
        lanos.board(new Policeman("Сергій"));
        lanos.board(new Policeman("Андрій"));
        lanos.board(new Policeman("Богдан"));
        lanos.board(new Policeman("Тарас"));
        Road road = new Road();
        road.addCarToRoad(marshrutka);
        road.addCarToRoad(taxi);
        road.addCarToRoad(lambo);
        road.addCarToRoad(ft);
        road.addCarToRoad(lanos);
        System.out.println("Загальна кількість людей на дорозі: " + road.getCountOfHumans());
        System.out.println();
    }

    private static class TestRunner {
        int passed = 0, failed = 0;
        void check(boolean cond, String msg) {
            if (cond) { passed++; System.out.println("✅ " + msg); }
            else { failed++; System.out.println("❌ " + msg); }
        }
        <T> void expect(Class<T> ex, Runnable r, String msg) {
            try { r.run(); failed++; System.out.println("❌ " + msg + " (очікувався " + ex.getSimpleName() + ")"); }
            catch (Throwable e) {
                if (ex.isInstance(e)) { passed++; System.out.println("✅ " + msg + " (спіймано " + ex.getSimpleName() + ")"); }
                else { failed++; System.out.println("❌ " + msg + " (спіймано " + e.getClass().getSimpleName() + ")"); }
            }
        }
        void summary() {
            System.out.println("\n=== ПІДСУМОК ТЕСТІВ ===");
            System.out.println("Успішно: " + passed + ", Провалено: " + failed);
            System.out.println("=======================");
        }
    }

    private static void runTests() {
        System.out.println("=== ТЕСТИ ===");
        TestRunner t = new TestRunner();

        try {
            Marshrutka<Human> m = new Marshrutka<>(3);
            m.board(new Regular("А"));
            m.board(new Policeman("Б"));
            m.board(new Firefighter("В"));
            t.check(m.getOccupiedCount() == 3, "Маршрутка приймає різних пасажирів");
            t.expect(IllegalStateException.class, () -> m.board(new Regular("Г")), "Маршрутка переповнена");
        } catch (Exception e) { t.check(false, "Помилка маршрутки"); }

        try {
            FireTruck f = new FireTruck(2);
            f.board(new Firefighter("X"));
            f.board(new Firefighter("Y"));
            t.check(f.getOccupiedCount() == 2, "Пожежна приймає пожежників");
            t.expect(IllegalStateException.class, () -> f.board(new Firefighter("Z")), "Пожежна переповнена");
            t.expect(IllegalArgumentException.class, () -> {
                @SuppressWarnings("unchecked") Vehicle v = f; v.board(new Regular("Зайвий"));
            }, "Пожежна не приймає звичайних пасажирів");
        } catch (Exception e) { t.check(false, "Помилка пожежної"); }

        try {
            Lanos l = new Lanos(2);
            l.board(new Policeman("П1"));
            l.board(new Policeman("П2"));
            t.check(l.getOccupiedCount() == 2, "Ланос приймає поліцейських");
            t.expect(IllegalArgumentException.class, () -> {
                @SuppressWarnings("unchecked") Vehicle v = l; v.board(new Regular("Ні"));
            }, "Ланос не приймає звичайних");
        } catch (Exception e) { t.check(false, "Помилка Ланосу"); }

        try {
            Marshrutka<Human> m2 = new Marshrutka<>(5);
            m2.board(new Regular("А"));
            m2.board(new Policeman("Б"));
            Taxi<Human> tx = new Taxi<>(1);
            tx.board(new Regular("В"));
            FireTruck f2 = new FireTruck(1);
            f2.board(new Firefighter("Г"));
            Road r = new Road();
            r.addCarToRoad(m2);
            r.addCarToRoad(tx);
            r.addCarToRoad(f2);
            t.check(r.getCountOfHumans() == 4, "Дорога правильно підраховує пасажирів");
        } catch (Exception e) { t.check(false, "Помилка дороги"); }

        try {
            Marshrutka<Human> m3 = new Marshrutka<>(2);
            Human a = new Regular("А");
            Human b = new Regular("Б");
            m3.board(a);
            t.expect(IllegalArgumentException.class, () -> m3.dropOff(b), "Видалення відсутнього пасажира");
            m3.board(b);
            m3.dropOff(a);
            t.check(m3.getOccupiedCount() == 1, "Висадка працює правильно");
        } catch (Exception e) { t.check(false, "Помилка висадки"); }

        t.summary();
    }
}
