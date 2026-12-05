package aoc2026;

@FunctionalInterface 
public interface PartFunction {
    
    Object call(AbstractDay day, String input) throws Exception;
}
