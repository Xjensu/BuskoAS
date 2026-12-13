// Код «до» для варианта 4: описание зависит от строкового типа.
public class ContainerFactoryBefore {
    public static void main(String[] args) {
        System.out.println(describe("DRY", 28));
        System.out.println(describe("REEFER", 25));
        System.out.println(describe("TANK", 24));
        System.out.println(describe("OPEN_TOP", 27));
    }
    static String describe(String containerType, double capacityTons) {
        if (containerType.equals("DRY")) {
            return "Сухой контейнер: грузоподъёмность " + capacityTons + " т, генеральные грузы";
        } else if (containerType.equals("REEFER")) {
            return "Рефрижератор: грузоподъёмность " + capacityTons + " т, охлаждённые грузы";
        } else if (containerType.equals("TANK")) {
            return "Танк-контейнер: грузоподъёмность " + capacityTons + " т, наливные грузы";
        }
        return "Неизвестный тип контейнера: " + containerType;
    }
}
