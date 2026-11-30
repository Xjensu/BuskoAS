
    
  
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlan {
    private static final double MAX_HOURS = 10.0;
    private final List<String> journal = new ArrayList<>();

    public record Brigade(String surname, double hours, boolean admitted) {}

    public String create(List<Brigade> brigades, int required, Path output)
            throws IOException {
        if (brigades == null) {
            throw new IllegalArgumentException("Требуется список бригад");
        }
        if (required < 0) {
            throw new IllegalArgumentException("Количество бригад не может быть отрицательным");
        }
        if (output == null) {
            throw new IllegalArgumentException("Требуется путь к файлу наряда");
        }

        List<Brigade> eligible = new ArrayList<>();
        int number = 0;
        for (Brigade brigade : brigades) {
            number++;
            if (brigade == null) {
                throw new IllegalArgumentException("Отсутствует бригада №" + number);
            }
            if (brigade.surname() == null || brigade.surname().isBlank()) {
                throw new IllegalArgumentException("Не указана фамилия бригады №" + number);
            }
            if (!Double.isFinite(brigade.hours()) || brigade.hours() < 0) {
                throw new IllegalArgumentException("Недопустимая длительность смены бригады №"
                        + number + ": " + brigade.hours());
            }
            if (brigade.admitted() && brigade.hours() <= MAX_HOURS) {
                eligible.add(brigade);
            }
        }
        if (required > eligible.size()) {
            throw new IllegalArgumentException("Требуется бригад: " + required
                    + ", доступно: " + eligible.size());
        }

        StringBuilder plan = new StringBuilder();
        for (int index = 0; index < required; index++) {
            plan.append(eligible.get(index).surname()).append("; ");
        }

        String result = plan.toString();
        Files.writeString(output, result);
        journal.add("Наряд сформирован: " + result);
        return result;
    }

    public List<String> journal() {
        return List.copyOf(journal);
    }

    public static void main(String[] args) throws IOException {
        Path output = args.length == 0 ? Path.of("shift-plan.txt") : Path.of(args[0]);
        List<Brigade> brigades = List.of(
                new Brigade("Иванов", 11.0, true),
                new Brigade("Петров", 0.0, true),
                new Brigade("Сидоров", 4.5, false),
                new Brigade("Козлов", 10.0, true)
        );
        ShiftPlan planner = new ShiftPlan();
        System.out.println("Наряд: " + planner.create(brigades, 2, output));
        System.out.println("Файл: " + output.toAbsolutePath());
    }
}


