// Код «до» для варианта 4: терминал напрямую вызывает получателей.
public class ContainerObserverBefore {
    public static void main(String[] args) {
        LegacyTerminal terminal = new LegacyTerminal("Гомель");
        terminal.containerArrived("CONT-3022");
        terminal.containerArrived("CONT-6701");
    }
}
class LegacyTerminal {
    private final String name;
    LegacyTerminal(String name) { this.name = name; }
    void containerArrived(String number) {
        System.out.println("[табло]  Контейнер " + number + " прибыл на терминал " + name);
        System.out.println("[журнал] " + name + ": зафиксировано прибытие контейнера " + number);
    }
}
