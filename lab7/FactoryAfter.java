// Factory Method: создание контейнеров на терминале (вариант 4).
public class FactoryAfter {
    private static int failedChecks;

    public static void main(String[] args) {
        ContainerCreator dryCreator = new DryContainerCreator();
        ContainerCreator reeferCreator = new ReeferContainerCreator();
        ContainerCreator tankCreator = new TankContainerCreator();
        verify(dryCreator, 28, "DRY", DryContainer.class);
        verify(reeferCreator, 25, "REEFER", ReeferContainer.class);
        verify(tankCreator, 24, "TANK", TankContainer.class);

        // Расширение: новые продукт и создатель, без изменения старых классов.
        ContainerCreator openTopCreator = new OpenTopContainerCreator();
        Container openTop = openTopCreator.createContainer(27);
        System.out.println(openTop.description());
        check("четвёртый тип создаётся через общий интерфейс",
                openTop.getClass() == OpenTopContainer.class && openTop.capacityTons() == 27);
        check("описание четвёртого типа", openTop.description().equals(
                "Open Top: грузоподъёмность 27.0 т, негабаритные грузы"));
        check("в старой реализации четвёртый тип отсутствовал",
                legacyDescription("OPEN_TOP", 27).equals("Неизвестный тип контейнера: OPEN_TOP"));
        finish();
    }

    // Проверка типов и поведения вынесена из вызывающего кода.
    private static void verify(ContainerCreator creator, double capacity, String type,
                               Class<? extends Container> expectedClass) {
        Container container = creator.createContainer(capacity);
        System.out.println(container.description());
        check(type + ": описание совпадает с кодом до",
                container.description().equals(legacyDescription(type, capacity)));
        check(type + ": грузоподъёмность и непустое описание",
                container.capacityTons() == capacity && !container.description().isEmpty()
                        && container.description().contains(Double.toString(capacity)));
        check(type + ": правильный класс продукта", container.getClass() == expectedClass);
    }

    // Эталон из ContainerFactoryBefore; используется только в тестах.
    private static String legacyDescription(String containerType, double capacityTons) {
        if (containerType.equals("DRY")) {
            return "Сухой контейнер: грузоподъёмность " + capacityTons + " т, генеральные грузы";
        } else if (containerType.equals("REEFER")) {
            return "Рефрижератор: грузоподъёмность " + capacityTons + " т, охлаждённые грузы";
        } else if (containerType.equals("TANK")) {
            return "Танк-контейнер: грузоподъёмность " + capacityTons + " т, наливные грузы";
        }
        return "Неизвестный тип контейнера: " + containerType;
    }

    private static void check(String name, boolean passed) {
        System.out.println((passed ? "[OK] " : "[FAIL] ") + name);
        if (!passed) failedChecks++;
    }

    private static void finish() {
        if (failedChecks > 0) throw new AssertionError("Не пройдено: " + failedChecks);
        System.out.println("Все проверки пройдены.");
    }
}

interface Container {
    String description();
    double capacityTons();
}

abstract class BaseContainer implements Container {
    private final double capacity;
    BaseContainer(double capacity) { this.capacity = capacity; }
    public double capacityTons() { return capacity; }
}

class DryContainer extends BaseContainer {
    DryContainer(double capacity) { super(capacity); }
    public String description() {
        return "Сухой контейнер: грузоподъёмность " + capacityTons() + " т, генеральные грузы";
    }
}

class ReeferContainer extends BaseContainer {
    ReeferContainer(double capacity) { super(capacity); }
    public String description() {
        return "Рефрижератор: грузоподъёмность " + capacityTons() + " т, охлаждённые грузы";
    }
}

class TankContainer extends BaseContainer {
    TankContainer(double capacity) { super(capacity); }
    public String description() {
        return "Танк-контейнер: грузоподъёмность " + capacityTons() + " т, наливные грузы";
    }
}

interface ContainerCreator {
    Container createContainer(double capacityTons);
}

class DryContainerCreator implements ContainerCreator {
    public Container createContainer(double capacityTons) { return new DryContainer(capacityTons); }
}
class ReeferContainerCreator implements ContainerCreator {
    public Container createContainer(double capacityTons) { return new ReeferContainer(capacityTons); }
}
class TankContainerCreator implements ContainerCreator {
    public Container createContainer(double capacityTons) { return new TankContainer(capacityTons); }
}

// Дополнение: ни один из трёх существующих создателей не изменяется.
class OpenTopContainer extends BaseContainer {
    OpenTopContainer(double capacity) { super(capacity); }
    public String description() {
        return "Open Top: грузоподъёмность " + capacityTons() + " т, негабаритные грузы";
    }
}
class OpenTopContainerCreator implements ContainerCreator {
    public Container createContainer(double capacityTons) { return new OpenTopContainer(capacityTons); }
}
