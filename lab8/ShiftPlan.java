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
        List<Brigade> eligible = new ArrayList<>();
        for (Brigade brigade : brigades) {
            if (brigade.admitted() && !(brigade.hours() > MAX_HOURS)) {
                eligible.add(brigade);
            }
        }

        StringBuilder plan = new StringBuilder();
        for (int index = 0; index < required; index++) {
            plan.append(eligible.get(index).surname()).append("; ");
        }

        String result = plan.toString();
        journal.add("Наряд сформирован: " + result);
        Files.writeString(output, result);
        return result;
    }

    public List<String> journal() {
        return journal;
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
