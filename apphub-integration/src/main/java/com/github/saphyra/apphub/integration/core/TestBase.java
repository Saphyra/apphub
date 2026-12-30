package com.github.saphyra.apphub.integration.core;

import com.github.saphyra.apphub.integration.core.connection.ConnectionProvider;
import com.github.saphyra.apphub.integration.core.driver.WebDriverProvider;
import com.github.saphyra.apphub.integration.core.exception.ExceptionConverter;
import com.github.saphyra.apphub.integration.core.feature_lock.FeatureLockListener;
import com.github.saphyra.apphub.integration.core.integration_server.IntegrationServer;
import com.github.saphyra.apphub.integration.core.testng.MethodCollectorSuiteListener;
import com.github.saphyra.apphub.integration.core.testng.PermitCount;
import com.github.saphyra.apphub.integration.core.testng.RetryAnalyzerAnnotatorSuiteListener;
import com.github.saphyra.apphub.integration.core.testng.SkipDisabledTestsInterceptor;
import com.github.saphyra.apphub.integration.core.util.AutoCloseableImpl;
import com.github.saphyra.apphub.integration.core.util.CacheItemWrapper;
import com.github.saphyra.apphub.integration.framework.Constants;
import com.github.saphyra.apphub.integration.framework.concurrent.ExecutorServiceBean;
import com.github.saphyra.apphub.integration.framework.db.dynamodb.DynamoDbUtil;
import com.github.saphyra.apphub.integration.framework.db.dynamodb.UserDynamoDbRepository;
import com.google.common.base.Stopwatch;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import static com.github.saphyra.apphub.integration.core.TestConfiguration.ENABLED_TEST_GROUPS;
import static java.util.Objects.isNull;

@Slf4j
@Listeners({SkipDisabledTestsInterceptor.class, MethodCollectorSuiteListener.class, RetryAnalyzerAnnotatorSuiteListener.class, FeatureLockListener.class})
public abstract class TestBase {
    public static final ExecutorServiceBean EXECUTOR_SERVICE = new ExecutorServiceBean(Executors.newCachedThreadPool());
    public static final ObjectMapper OBJECT_MAPPER_WRAPPER = new ObjectMapper();

    private static final Semaphore SEMAPHORE = new Semaphore(TestConfiguration.AVAILABLE_PERMITS, true);

    private static final ThreadLocal<String> TEST_METHOD_NAME = new ThreadLocal<>();
    protected static final ThreadLocal<CacheItemWrapper<Integer>> SERVER_PORT_CACHED_ITEM = new ThreadLocal<>();
    private static final ThreadLocal<Stopwatch> DURATION_STOPWATCH = new ThreadLocal<>();
    private static final OffsetDateTime TEST_START_TIME = OffsetDateTime.now();

    public static String getTestMethodName() {
        return TEST_METHOD_NAME.get();
    }

    protected static int getServerPort() {
        CacheItemWrapper<Integer> port = SERVER_PORT_CACHED_ITEM.get();
        if (isNull(port)) {
            port = ConnectionProvider.getServerPort();
            SERVER_PORT_CACHED_ITEM.set(port);
        }

        return port.getItem();
    }

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        log.info("Thread count: {}", TestConfiguration.AVAILABLE_PERMITS);
        log.info("Disabled test groups: {}", TestConfiguration.DISABLED_TEST_GROUPS);
        log.info("Enabled test groups: {}", ENABLED_TEST_GROUPS);
        log.info("ServerPort: {}", TestConfiguration.SERVER_PORT);
        log.info("DatabasePort: {}", TestConfiguration.DATABASE_PORT);
        log.info("DatabaseName: {}", TestConfiguration.DATABASE_NAME);
        log.info("RestLoggingEnabled: {}", TestConfiguration.REST_LOGGING_ENABLED);
        log.info("IntegrationServerEnabled: {}", TestConfiguration.INTEGRATION_SERVER_ENABLED);
        log.info("IntegrationServerPort: {}", TestConfiguration.INTEGRATION_SERVER_PORT);
        log.info("Pre-create WebDrivers: {}", TestConfiguration.PRE_CREATE_WEB_DRIVERS);
        log.info("Server connection cache enabled: {}", TestConfiguration.SERVER_CONNECTION_CACHE_ENABLED);
        log.info("Database connection cache enabled: {}", TestConfiguration.DATABASE_CONNECTION_CACHE_ENABLED);
        log.info("Namespace name: {}", TestConfiguration.NAMESPACE_NAME);
        log.info("Browser startup limit: {}", TestConfiguration.BROWSER_STARTUP_LIMIT);
        log.info("Retry enabled: {}", TestConfiguration.RETRY_ENABLED);
        log.info("Retry count: {}", TestConfiguration.MAX_RETRY_COUNT);
        log.info("DynamoDB region: {}", TestConfiguration.DYNAMO_DB_REGION);
        log.info("DynamoDB accessKeyId: {}", TestConfiguration.DYNAMO_DB_ACCESS_KEY_ID);
        log.info("DynamoDB host: {}", TestConfiguration.DYNAMO_DB_HOST);
        log.info("Environment: {}", TestConfiguration.ENVIRONMENT);

        IntegrationServer.start();

        //Checking if database is accessible
        // noinspection unused
        try (AutoCloseableImpl<Connection> conn = ConnectionProvider.getDatabaseConnection()) {
            log.info("Database connection successfully tested");
        } catch (Exception e) {
            log.error("Database check failed", e);
            System.exit(1);
        }

        try {
            CacheItemWrapper<Integer> serverPort = ConnectionProvider.getServerPort();
            ConnectionProvider.releaseServerPort(serverPort);
            log.info("API connection successfully tested");
        } catch (Exception e) {
            log.error("API check failed", e);
            System.exit(1);
        }

        try {
            DynamoDbUtil.checkConnection();
            log.info("DynamoDB connection successfully tested");
        } catch (Exception e) {
            log.error("DynamoDB connection check failed", e);
            System.exit(1);
        }

        System.setProperty("testng.show.stack.frames", "true");
    }

    public static boolean isEnabled(ITestNGMethod method) {
        List<String> groups = Arrays.asList(method.getGroups());

        String methodName = method.getMethodName();
        String className = method.getRealClass().getSimpleName();
        String packageName = method.getRealClass().getPackageName();
        if (ENABLED_TEST_GROUPS.contains(methodName) || ENABLED_TEST_GROUPS.contains(className) || ENABLED_TEST_GROUPS.contains(packageName)) {
            return true;
        }

        return TestConfiguration.DISABLED_TEST_GROUPS.stream()
            .noneMatch(groups::contains)
            && ENABLED_TEST_GROUPS.stream()
            .anyMatch(groups::contains);
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        StatusLogger.logTestStartOrder();

        WebDriverProvider.stopDrivers();
        ConnectionProvider.shutdownCaches();

        deleteTestUsers();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpMethod(Method method) throws InterruptedException {
        if (IntegrationServer.isSkipped()) {
            throw new SkipException("Test run aborted");
        }

        TestGroupValidator.validateTestGroups(method);

        StatusLogger.removeFinishedTest(method);
        String testMethod = method.getDeclaringClass().getSimpleName() + "-" + method.getName();

        log.debug("Available permits before acquiring: {}", SEMAPHORE.availablePermits());
        Stopwatch stopwatch = Stopwatch.createStarted();
        acquirePermit(method, stopwatch, getPermitCount(method));
        DURATION_STOPWATCH.set(Stopwatch.createStarted());

        TEST_METHOD_NAME.set(testMethod.toLowerCase());
        StatusLogger.addToStartOrder(method);
    }

    public static int getPermitCount(Method method) {
        PermitCount.PermitCountType permitCountType = Optional.ofNullable(method.getAnnotation(PermitCount.class))
            .map(PermitCount::value)
            .orElse(PermitCount.PermitCountType.ONE);

        return switch (permitCountType) {
            case ONE -> 1;
            case ALL -> TestConfiguration.AVAILABLE_PERMITS;
            case NONE -> 0;
        };
    }

    private static synchronized void acquirePermit(Method method, Stopwatch stopwatch, int permits) throws InterruptedException {
        SEMAPHORE.acquire(permits);
        stopwatch.stop();
        log.debug("Permit(s) acquired for test {} in {}ms. Permits left: {}", method.getName(), stopwatch.elapsed(TimeUnit.MILLISECONDS), SEMAPHORE.availablePermits());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownMethod(Method method, ITestResult testResult) {
        String methodName = method.getName();

        Stopwatch stopwatch = DURATION_STOPWATCH.get();
        if (isNull(stopwatch)) {
            log.info("Test is skipped.");
            return;
        }
        long duration = stopwatch.stop()
            .elapsed(TimeUnit.MILLISECONDS);

        IntegrationServer.reportTestCaseRun(method, duration, testResult.getStatus() == ITestResult.SUCCESS);

        log.debug("Available permits before releasing: {}", SEMAPHORE.availablePermits());
        SEMAPHORE.release(getPermitCount(method));
        log.debug("Available permits after releasing {}: {}", methodName, SEMAPHORE.availablePermits());

        StatusLogger.incrementFinishedTestCount(method, duration);

        TEST_METHOD_NAME.remove();
        DURATION_STOPWATCH.remove();
        if (!isNull(SERVER_PORT_CACHED_ITEM.get())) {
            ConnectionProvider.releaseServerPort(SERVER_PORT_CACHED_ITEM.get());
            SERVER_PORT_CACHED_ITEM.remove();
        }

        log.debug("Test {} completed", methodName);

        if (ITestResult.FAILURE == testResult.getStatus()) {
            saveStackTrace(testResult.getTestClass().getRealClass().getName(), testResult.getName(), testResult.getThrowable());
        }
    }

    @SneakyThrows
    private void saveStackTrace(String className, String method, Throwable throwable) {
        String directory = getReportDirectory(className, method);
        String fileName = directory + "/exception.json";
        log.debug("Exception fileName: {}", fileName);

        String exception = isNull(throwable) ? "null" : OBJECT_MAPPER_WRAPPER.writeValueAsString(ExceptionConverter.map(throwable));

        Path filePath = Paths.get(fileName);
        Path dirPath = Paths.get(directory);

        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        Files.writeString(filePath, exception);
    }

    protected String getReportDirectory(String className, String method) {
        String[] split = className.split("\\.");
        String clazz = split[split.length - 1];

        return "error_report/" + TEST_START_TIME.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm_ss")) + "/" + getTestType() + "/" + clazz + "_" + method + "_" + className.hashCode();
    }

    protected abstract String getTestType();

    private synchronized static void deleteTestUsers() {
        log.debug("Deleting testUsers...");
        UserDynamoDbRepository.markForDeleteWhenEmailEndsWith(Constants.CREDENTIAL_PREFIX);
    }
}
