package sortingClean;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;

import java.util.HashMap;
import java.util.Map;

@Aspect
public class TimingAspect {

    private long totalStartTime;
    private long currentSortStartTime;

    // מבני נתונים לשמירת כמות ההרצות והזמן הכולל לכל אלגוריתם
    private Map<String, Integer> runCounts = new HashMap<>();
    private Map<String, Long> runTimes = new HashMap<>();

    // Pointcut שמכוון לפונקציה הראשית שמריצה את כל האלגוריתמים
    @Pointcut("execution(* sortingClean.AlgorithmRunner.runAlgorithms(..))")
    public void runAlgorithmsPointcut() {}

    // Pointcut שמכוון לכל פונקציות ה-sort במחלקות שמממשות את הממשק SortingAlgorithm
    @Pointcut("execution(* sortingClean.SortingAlgorithm+.sort(..))")
    public void sortPointcut() {}

    // מתחיל את המדידה הכוללת לפני ש-runAlgorithms מתחילה
    @Before("runAlgorithmsPointcut()")
    public void beforeRunAlgorithms() {
        runCounts.clear();
        runTimes.clear();
        totalStartTime = System.currentTimeMillis();
    }

    // מדפיס את התוצאות הסופיות בדיוק בפורמט הנדרש לאחר ש-runAlgorithms מסתיימת
    @After("runAlgorithmsPointcut()")
    public void afterRunAlgorithms() {
        long totalTime = System.currentTimeMillis() - totalStartTime;
        System.out.println("Total time of running all sort functions was " + totalTime + " ms");
        System.out.println("In detail:");

        for (Map.Entry<String, Integer> entry : runCounts.entrySet()) {
            String algName = entry.getKey();
            int count = entry.getValue();
            long time = runTimes.getOrDefault(algName, 0L);
            System.out.println("Function sort in " + algName + " ran " + count + " times and took in total " + time + " ms");
        }
    }

    // שומר את זמן ההתחלה לפני כל קריאה לפונקציית sort
    @Before("sortPointcut()")
    public void beforeSort() {
        currentSortStartTime = System.currentTimeMillis();
    }

    // מחשב את הזמן שלקחה פונקציית ה-sort הספציפית ומוסיף למאגר
    @After("sortPointcut() && target(targetObject)")
    public void afterSort(Object targetObject) {
        long timeTaken = System.currentTimeMillis() - currentSortStartTime;

        // חילוץ שם המחלקה (למשל: QuickSort, BubbleSort)
        String algName = targetObject.getClass().getSimpleName();

        runCounts.put(algName, runCounts.getOrDefault(algName, 0) + 1);
        runTimes.put(algName, runTimes.getOrDefault(algName, 0L) + timeTaken);
    }
}