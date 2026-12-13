// Observer: оповещение о прибытии контейнера (вариант 4).
import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {
    private static int failedChecks;

    public static void main(String[] args) {
        ContainerTerminal terminal = new ContainerTerminal("Гомель");
        List<String> deliveryOrder = new ArrayList<>();
        DisplayListener display = new DisplayListener(deliveryOrder);
        JournalListener journal = new JournalListener(deliveryOrder);
        MailingListener mailing = new MailingListener(deliveryOrder);
        terminal.addListener(display);
        terminal.addListener(journal);
        terminal.addListener(mailing);
        terminal.addListener(display); // повторная подписка не создаёт дубликат

        terminal.containerArrived("CONT-3022");
        String firstEvent = "Гомель:CONT-3022";
        check("журнал получил ровно одну запись", journal.events().size() == 1);
        check("все подписчики получили одинаковое событие",
                display.events().equals(List.of(firstEvent))
                && journal.events().equals(List.of(firstEvent))
                && mailing.events().equals(List.of(firstEvent)));
        check("табло и журнал сохраняют старое поведение",
                display.messages().equals(List.of("[табло]  Контейнер CONT-3022 прибыл на терминал Гомель"))
                && journal.messages().equals(List.of("[журнал] Гомель: зафиксировано прибытие контейнера CONT-3022")));
        check("порядок соответствует регистрации", deliveryOrder.equals(List.of("табло", "журнал", "рассылка")));
        System.out.println("Порядок первого события: " + deliveryOrder);

        terminal.removeListener(journal);
        // Расширение: АСУ подписывается через тот же интерфейс.
        SystemListener automation = new SystemListener(deliveryOrder);
        terminal.addListener(automation);
        deliveryOrder.clear();
        terminal.containerArrived("CONT-6701");
        String secondEvent = "Гомель:CONT-6701";
        check("после отписки журнал не получил новую запись", journal.events().equals(List.of(firstEvent)));
        check("оставшиеся подписчики получили оба события",
                display.events().equals(List.of(firstEvent, secondEvent))
                && mailing.events().equals(List.of(firstEvent, secondEvent)));
        check("четвёртый наблюдатель получил событие", automation.events().equals(List.of(secondEvent)));
        check("порядок после отписки и расширения", deliveryOrder.equals(List.of("табло", "рассылка", "АСУ")));
        System.out.println("Порядок второго события: " + deliveryOrder);
        finish();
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

interface ArrivalListener {
    void onContainerArrived(String terminalName, String containerNumber);
}

class ContainerTerminal {
    private final String terminalName;
    private final List<ArrivalListener> listeners = new ArrayList<>();
    ContainerTerminal(String terminalName) { this.terminalName = terminalName; }
    void addListener(ArrivalListener listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }
    void removeListener(ArrivalListener listener) { listeners.remove(listener); }
    void containerArrived(String containerNumber) {
        // Снимок списка позволяет подписываться/отписываться во время уведомления.
        for (ArrivalListener listener : new ArrayList<>(listeners)) {
            listener.onContainerArrived(terminalName, containerNumber);
        }
    }
}

abstract class RecordingListener implements ArrivalListener {
    private final List<String> events = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private final List<String> deliveryOrder;
    RecordingListener(List<String> deliveryOrder) { this.deliveryOrder = deliveryOrder; }
    protected void record(String name, String terminal, String number, String message) {
        events.add(terminal + ":" + number);
        messages.add(message);
        deliveryOrder.add(name);
        System.out.println(message);
    }
    List<String> events() { return List.copyOf(events); }
    List<String> messages() { return List.copyOf(messages); }
}

class DisplayListener extends RecordingListener {
    DisplayListener(List<String> order) { super(order); }
    public void onContainerArrived(String terminalName, String containerNumber) {
        record("табло", terminalName, containerNumber,
                "[табло]  Контейнер " + containerNumber + " прибыл на терминал " + terminalName);
    }
}
class JournalListener extends RecordingListener {
    JournalListener(List<String> order) { super(order); }
    public void onContainerArrived(String terminalName, String containerNumber) {
        record("журнал", terminalName, containerNumber,
                "[журнал] " + terminalName + ": зафиксировано прибытие контейнера " + containerNumber);
    }
}
class MailingListener extends RecordingListener {
    MailingListener(List<String> order) { super(order); }
    public void onContainerArrived(String terminalName, String containerNumber) {
        record("рассылка", terminalName, containerNumber,
                "[рассылка] " + terminalName + ": прибыл контейнер " + containerNumber);
    }
}
// Новый подписчик не требует изменений в ContainerTerminal.
class SystemListener extends RecordingListener {
    SystemListener(List<String> order) { super(order); }
    public void onContainerArrived(String terminalName, String containerNumber) {
        record("АСУ", terminalName, containerNumber,
                "[АСУ] " + terminalName + ": прибыл контейнер " + containerNumber);
    }
}
