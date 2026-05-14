package edu.aust.rbfotp.core;

import edu.aust.rbfotp.config.SimulationConfig;
import edu.aust.rbfotp.control.AdaptiveAdmissionController;
import edu.aust.rbfotp.control.AdmissionDecision;
import edu.aust.rbfotp.control.DynamicUpperBoundController;
import edu.aust.rbfotp.predictor.PredictionResult;
import edu.aust.rbfotp.predictor.RandomForestOverloadPredictor;
import edu.aust.rbfotp.predictor.RuntimeFeatureCollector;
import edu.aust.rbfotp.predictor.RuntimeFeatures;
import edu.aust.rbfotp.util.CsvLogger;
import edu.aust.rbfotp.util.SystemMetrics;

import java.io.IOException;
import java.util.List;

/**
 * Main object-oriented implementation of FOTP integrated with a Random-Forest
 * overload predictor.
 */
public class RbfotpEngine implements AutoCloseable {
    private final SimulationConfig config;
    private final Receiver receiver;
    private final Counter counter;
    private final FrequencyDetector frequencyDetector;
    private final ServiceTimeTable serviceTimeTable;
    private final TagBinder tagBinder;
    private final STCalculator stCalculator;
    private final ThroughputDetector throughputDetector;
    private final OverloadMonitor overloadMonitor;
    private final DTSController dtsController;
    private final DynamicUpperBoundController upperBoundController;
    private final AdaptiveAdmissionController admissionController;
    private final RandomForestOverloadPredictor predictor;
    private final ThreadPoolManager threadPoolManager;
    private final RuntimeFeatureCollector featureCollector;
    private final CsvLogger predictionLogger;

    public RbfotpEngine(SimulationConfig config) throws IOException {
        this.config = config;
        this.receiver = new Receiver();
        this.counter = new Counter();
        this.frequencyDetector = new FrequencyDetector(5);
        this.serviceTimeTable = new ServiceTimeTable();
        this.tagBinder = new TagBinder(serviceTimeTable);
        this.stCalculator = new STCalculator(serviceTimeTable);
        this.throughputDetector = new ThroughputDetector(5);
        this.overloadMonitor = new OverloadMonitor(config);
        this.dtsController = new DTSController(config.getMinimumPoolSize(), config.getMaximumPoolSize(), 0.75);
        this.upperBoundController = new DynamicUpperBoundController(config);
        this.admissionController = new AdaptiveAdmissionController(config);
        this.predictor = RandomForestOverloadPredictor.defaultModel(config.getOverloadProbabilityThreshold());
        ResponseSender responseSender = new ResponseSender(response -> { });
        this.threadPoolManager = new ThreadPoolManager(
                config.getInitialPoolSize(),
                config.getMaximumPoolSize(),
                config.getQueueCapacity(),
                stCalculator,
                throughputDetector,
                counter,
                responseSender
        );
        this.featureCollector = new RuntimeFeatureCollector(
                frequencyDetector,
                stCalculator,
                throughputDetector,
                threadPoolManager,
                new SystemMetrics()
        );
        this.predictionLogger = new CsvLogger(config.getPredictorLogPath(),
                "second," + RuntimeFeatures.csvHeader() + ",overload_probability,predicted_label,actual_overload_label,admission_decision");
    }

    public void processSecond(int second, List<Request> requests) {
        for (Request request : requests) {
            counter.incrementReceived();
            frequencyDetector.markRequest();
            Request received = receiver.receive(request);
            tagBinder.bind(received);

            RuntimeFeatures features = featureCollector.collect();
            PredictionResult prediction = predictor.predict(features);
            AdmissionDecision decision = admissionController.decide(prediction);

            if (decision == AdmissionDecision.REJECT) {
                received.setStatus(RequestStatus.REJECTED);
                counter.incrementRejected();
            } else {
                if (decision == AdmissionDecision.THROTTLE) {
                    received.setStatus(RequestStatus.THROTTLED);
                    counter.incrementThrottled();
                    sleepQuietly(2);
                }
                boolean submitted = threadPoolManager.submit(received);
                if (submitted) {
                    counter.incrementAccepted();
                }
            }
        }

        RuntimeFeatures endOfSecondFeatures = featureCollector.collect();
        PredictionResult endOfSecondPrediction = predictor.predict(endOfSecondFeatures);
        boolean actualOverload = overloadMonitor.computeActualOverloadLabel(endOfSecondFeatures);
        AdmissionDecision endOfSecondDecision = admissionController.decide(endOfSecondPrediction);
        resizePool(endOfSecondFeatures, endOfSecondPrediction);
        logPrediction(second, endOfSecondFeatures, endOfSecondPrediction, actualOverload, endOfSecondDecision);

        frequencyDetector.endSecond();
        throughputDetector.endSecond();
    }

    private void resizePool(RuntimeFeatures features, PredictionResult prediction) {
        int recommended = dtsController.recommendPoolSize(features.lambda(), features.avgServiceTimeMs());
        int dynamicUpperBound = upperBoundController.computeDynamicUpperBound(prediction.overloadProbability(), recommended);
        int newCore = Math.max(config.getMinimumPoolSize(), Math.min(recommended, dynamicUpperBound));
        threadPoolManager.resize(newCore, dynamicUpperBound);
    }

    private void logPrediction(int second,
                               RuntimeFeatures features,
                               PredictionResult prediction,
                               boolean actualOverload,
                               AdmissionDecision decision) {
        predictionLogger.writeRow(String.format("%d,%s,%.6f,%d,%d,%s",
                second,
                features.toCsv(),
                prediction.overloadProbability(),
                prediction.predictedLabel(),
                actualOverload ? 1 : 0,
                decision));
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Counter getCounter() { return counter; }
    public ThreadPoolManager getThreadPoolManager() { return threadPoolManager; }

    @Override
    public void close() throws Exception {
        threadPoolManager.close();
        predictionLogger.close();
    }
}
