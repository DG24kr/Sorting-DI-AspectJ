package sortingClean;

import org.jboss.weld.environment.se.WeldContainer;
import javax.enterprise.inject.Produces;
import javax.enterprise.inject.se.SeContainerInitializer;
import java.util.concurrent.ThreadLocalRandom;

public class MainApp {

    public static void main(String[] args) {
        // אתחול WeldContainer ללא שימוש באופרטור new, בהתאם לדרישות
        WeldContainer container = (WeldContainer) SeContainerInitializer.newInstance().initialize();

        // שליפת ה-AlgorithmRunner דרך ה-Container והרצתו
        AlgorithmRunner algorithmRunner = container.select(AlgorithmRunner.class).get();
        algorithmRunner.runAlgorithms();

        container.shutdown();
    }

    // Producer עבור אלגוריתם ריבועי
    @Produces
    @Quadratic
    public SortingAlgorithm<Integer> produceQuadratic(BubbleSort bubbleSort) {
        return bubbleSort;
    }

    // Producer עבור אלגוריתם NlogN
    @Produces
    @NLogN
    public SortingAlgorithm<Integer> produceNLogN(QuickSort quickSort) {
        return quickSort;
    }

    // Producer עבור גודל המערך
    @Produces
    @ArraySize
    public int produceArraySize() {
        return 10000;
    }

    // Producer עבור האלגוריתמים האקראיים (הפונקציה שהועברה ומוזרקת ללא new)
    @Produces
    @RandomAlgo
    public SortingAlgorithm<Integer> makeRandomSortingAlgorithm(
            QuickSort q, MergeSort m, BubbleSort b, InsertionSort i) {

        int choice = ThreadLocalRandom.current().nextInt(4);
        switch (choice) {
            case 0:
                return q;
            case 1:
                return m;
            case 2:
                return b;
            case 3:
                return i;
            default:
                return q;
        }
    }
}