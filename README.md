# RBFOTP JavaSE-17 Project

This Eclipse-ready project implements an object-oriented skeleton of **FOTP integrated with a Random-Forest-based predictive overload management scheme**.

## Main class

Run:

```text
edu.aust.rbfotp.Main
```

## Key modules

- `Receiver`, `Counter`, `FrequencyDetector`, `TagBinder`, `ServiceTimeTable`, `DTSController`
- `ThreadPoolManager`, `STCalculator`, `ThroughputDetector`, `OverloadMonitor`, `ResponseSender`
- `RuntimeFeatureCollector`, `RandomForestOverloadPredictor`
- `AdaptiveAdmissionController`, `DynamicUpperBoundController`

## Notes

- The included Random Forest is a pure Java inference-only ensemble with hand-configured example trees.
- Replace `RandomForestOverloadPredictor.defaultModel(...)` with your trained RF thresholds or model export for real experiments.
- The project logs prediction decisions to `logs/rf_predictor_log.csv`.
- JavaSE-17 compatible; no external libraries required.
