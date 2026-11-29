package linkedlistviz.ui;

import javax.swing.Timer;

import linkedlistviz.step.OperationRun;
import linkedlistviz.step.Step;

/**
 * Plays back the steps of one operation: next, back, jump, play/pause.
 * The list has already been changed when the steps arrive; this class only moves through them.
 */
final class StepPlayer {

    interface Listener {
        void stepChanged();

        void playStateChanged();
    }

    private OperationRun run;
    private int index;
    private final Timer timer;
    private Listener listener;

    StepPlayer() {
        timer = new Timer(900, e -> {
            if (index < count() - 1) {
                go(index + 1);
            } else {
                stop();
            }
        });
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Starts a new operation. Instant mode jumps straight to its final state. */
    void load(OperationRun newRun, boolean autoplay, boolean instant) {
        timer.stop();
        run = newRun;
        if (instant) {
            index = count() - 1;
        } else {
            index = 0;
            if (autoplay && count() > 1) timer.start();
        }
        listener.stepChanged();
        listener.playStateChanged();
    }

    OperationRun run() {
        return run;
    }

    Step current() {
        return run == null ? null : run.steps().get(index);
    }

    int index() {
        return index;
    }

    int count() {
        return run == null ? 0 : run.steps().size();
    }

    boolean isPlaying() {
        return timer.isRunning();
    }

    boolean atEnd() {
        return index >= count() - 1;
    }

    void next() {
        stop();
        if (index < count() - 1) go(index + 1);
    }

    void back() {
        stop();
        if (index > 0) go(index - 1);
    }

    void first() {
        stop();
        go(0);
    }

    void last() {
        stop();
        go(count() - 1);
    }

    void jump(int target) {
        stop();
        go(Math.max(0, Math.min(count() - 1, target)));
    }

    void togglePlay() {
        if (isPlaying()) {
            stop();
            return;
        }
        if (count() <= 1) return;
        if (atEnd()) go(0);   // play again from the start
        timer.start();
        listener.playStateChanged();
    }

    void stop() {
        if (timer.isRunning()) {
            timer.stop();
            listener.playStateChanged();
        }
    }

    /** Milliseconds between steps while playing. */
    void setDelay(int ms) {
        timer.setDelay(ms);
        timer.setInitialDelay(ms);
    }

    private void go(int newIndex) {
        if (run == null || newIndex == index) return;
        index = newIndex;
        listener.stepChanged();
    }
}
