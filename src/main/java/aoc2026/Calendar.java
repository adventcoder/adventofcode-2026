package aoc2026;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "aoc2026", description = "Advent of Code 2026", mixinStandardHelpOptions = true)
public class Calendar {

    public static void main(String[] args) throws Exception {
        CommandLine cmd = new CommandLine(new Calendar());
        registerDays(cmd);

        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    private static void registerDays(CommandLine cmd) throws Exception {
        Reflections reflections = new Reflections("aoc2026", Scanners.SubTypes);
        Set<Class<? extends AbstractDay>> dayClasses = reflections.getSubTypesOf(AbstractDay.class);

        List<AbstractDay> days = new ArrayList<>();
        for (Class<? extends AbstractDay> dayClass : dayClasses) {
            if (Modifier.isAbstract(dayClass.getModifiers())) continue;

            days.add(AbstractDay.newInstance(dayClass));
        }

        days.sort(Comparator.comparing(day -> day.getClass().getSimpleName())); //TODO: natsort day numbers

        days.forEach(day -> cmd.addSubcommand(day.getClass().getSimpleName(), new CommandLine(day)));
    }
}