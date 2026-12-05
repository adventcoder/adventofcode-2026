package aoc2026;

@FunctionalInterface 
public interface PartFunction {
    
    Object call(String input) throws Exception;
}
