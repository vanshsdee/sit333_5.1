package sit707_week5;

import org.junit.Assert;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * WeatherControllerTest - Restructured using AAA (Arrange, Act, Assert)
 * standard and FIRST principles (Fast, Isolated, Repeatable,
 * Self-validating, Timely).
 *
 * Key optimisations:
 * - @BeforeClass: getInstance() called ONCE for all tests (not per test)
 * - @AfterClass:  close() called ONCE after all tests finish
 * - Hourly temperatures fetched ONCE in @BeforeClass and stored in array
 * - No slow operations inside individual @Test methods
 */
public class WeatherControllerTest {

    // ---------------------------------------------------------------
    // ARRANGE (shared state — set up once for the entire test class)
    // ---------------------------------------------------------------

    // Fill in YOUR details here to fix the two failing tests
    private static final String STUDENT_ID   = "225188455";   
    private static final String STUDENT_NAME = "Vansh Sharma";  

    private static WeatherController wController;

    // Stores all hourly temperatures fetched once in @BeforeClass
    private static double[] hourlyTemperatures;
    private static int nHours;

    /**
     * @BeforeClass runs ONCE before any test in this class.
     * Handles the slow getInstance() and the slow getTemperatureForHour() loop,
     * so individual @Test methods stay fast.
     */
    @BeforeClass
    public static void setUp() {
        System.out.println("+++ setUp (BeforeClass) +++");

        // --- ARRANGE: initialise the controller (slow — done only once) ---
        wController = WeatherController.getInstance();

        nHours = wController.getTotalHours();
        hourlyTemperatures = new double[nHours];

        // --- ACT: fetch every hour's temperature once and cache locally ---
        // getTemperatureForHour is slow, so we do this ONCE here, not inside
        // each @Test method.
        for (int i = 0; i < nHours; i++) {
            // Hour parameter is 1-based
            hourlyTemperatures[i] = wController.getTemperatureForHour(i + 1);
        }

        System.out.println("setUp complete. Hours: " + nHours);
    }

    /**
     * @AfterClass runs ONCE after ALL tests have finished.
     * Note: close() is NOT called between tests, because calling it would
     * reset the singleton and reinitialise random temperatures, breaking
     * the shared hourlyTemperatures array used by all tests.
     */
    @AfterClass
    public static void tearDown() {
        System.out.println("+++ tearDown (AfterClass) +++");

        // --- AFTER: shut down the controller (slow — done only once) ---
        if (wController != null) {
            wController.close();
        }
    }

    // ---------------------------------------------------------------
    // Test 1 & 2: Student identity
    // ---------------------------------------------------------------

    @Test
    public void testStudentIdentity() {
        // Arrange
        String studentId = STUDENT_ID;

        // Assert
        Assert.assertNotNull("Student ID is null", studentId);
        Assert.assertFalse("Student ID is empty", studentId.isEmpty());
    }

    @Test
    public void testStudentName() {
        // Arrange
        String studentName = STUDENT_NAME;

        // Assert
        Assert.assertNotNull("Student name is null", studentName);
        Assert.assertFalse("Student name is empty", studentName.isEmpty());
    }

    // ---------------------------------------------------------------
    // Test 3: Minimum temperature
    // ---------------------------------------------------------------

    @Test
    public void testTemperatureMin() {
        System.out.println("+++ testTemperatureMin +++");

        // --- ARRANGE: calculate expected minimum from locally stored values ---
        double expectedMin = Double.MAX_VALUE;
        for (double temp : hourlyTemperatures) {
            if (temp < expectedMin) {
                expectedMin = temp;
            }
        }

        // --- ACT: retrieve cached minimum from controller (fast cache call) ---
        double cachedMin = wController.getTemperatureMinFromCache();

        // --- ASSERT: cached value must match our independently calculated min ---
        Assert.assertEquals(
            "Cached min temperature does not match calculated min",
            expectedMin,
            cachedMin,
            0.0001  // delta for floating point comparison
        );
    }

    // ---------------------------------------------------------------
    // Test 4: Maximum temperature
    // ---------------------------------------------------------------

    @Test
    public void testTemperatureMax() {
        System.out.println("+++ testTemperatureMax +++");

        // --- ARRANGE: calculate expected maximum from locally stored values ---
        double expectedMax = Double.MIN_VALUE;
        for (double temp : hourlyTemperatures) {
            if (temp > expectedMax) {
                expectedMax = temp;
            }
        }

        // --- ACT: retrieve cached maximum from controller (fast cache call) ---
        double cachedMax = wController.getTemperatureMaxFromCache();

        // --- ASSERT ---
        Assert.assertEquals(
            "Cached max temperature does not match calculated max",
            expectedMax,
            cachedMax,
            0.0001
        );
    }

    // ---------------------------------------------------------------
    // Test 5: Average temperature
    // ---------------------------------------------------------------

    @Test
    public void testTemperatureAverage() {
        System.out.println("+++ testTemperatureAverage +++");

        // --- ARRANGE: calculate expected average from locally stored values ---
        double sum = 0;
        for (double temp : hourlyTemperatures) {
            sum += temp;
        }
        double expectedAverage = sum / nHours;

        // --- ACT: retrieve cached average from controller (fast cache call) ---
        double cachedAverage = wController.getTemperatureAverageFromCache();

        // --- ASSERT ---
        Assert.assertEquals(
            "Cached average temperature does not match calculated average",
            expectedAverage,
            cachedAverage,
            0.0001
        );
    }

}