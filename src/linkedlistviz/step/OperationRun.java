package linkedlistviz.step;

import java.util.List;

/** Everything one operation produced: its title, cost, pseudocode, steps and return value. */
public record OperationRun(String title, String cost, List<String> code, List<Step> steps, Object result) {

    public Step last() {
        return steps.get(steps.size() - 1);
    }

    public boolean failed() {
        return last().kind() == Step.Kind.ERROR;
    }
}
