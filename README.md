# SciVera – AI Experiment Reliability Assistant

**Making practical science experiments more reliable through AI.**

## Overview

SciVera is a mobile-first AI-powered experiment reliability assistant designed to help students identify potential errors in practical experiments and improve the quality of their measurements.

Unlike conventional experiment applications that primarily collect and visualize data, SciVera focuses on evaluating measurement reliability, explaining possible errors and recommending corrective actions.

## Problem

Students conducting practical experiments may encounter:
- Missing or inconsistent measurements.
- Sensor instability and excessive noise.
- Improper device positioning.
- Environmental interference.
- Difficulty identifying experimental errors.

## Proposed Solution

SciVera aims to:
- Monitor experiment measurements in real time.
- Detect potential data-quality issues.
- Explain possible sources of errors.
- Recommend corrective actions.
- Provide a VALID, REPEAT or INCONCLUSIVE assessment.

## Initial Prototype

The first prototype will focus on a smartphone-based Physics motion experiment using the phone's accelerometer and gyroscope.

Planned capabilities:
1. Live sensor data collection.
2. Measurement-quality monitoring.
3. Potential error detection.
4. Actionable feedback.
5. Experiment-quality reporting.

## Technology Direction

- Mobile application: Android
- Sensors: Smartphone accelerometer and gyroscope
- AI: Lightweight, explainable data-quality analysis
- Data visualization: Real-time measurement display


## System Architecture

The following diagram illustrates the planned SciVera architecture, from smartphone sensor acquisition to experiment reliability assessment and student feedback.

```mermaid
flowchart TD
    A[Student] --> B[SciVera Android App]
    B --> C[Experiment Selection]
    C --> D[Physics Motion Experiment]
    D --> E[Accelerometer and Gyroscope]
    E --> F[Sensor Data Acquisition]
    F --> G[Data Preprocessing]
    G --> H[Data Quality Analysis]
    H --> I[Experiment Assessment Engine]
    I --> J[VALID / REPEAT / INCONCLUSIVE]
    J --> K[AI-Assisted Error Explanation]
    K --> L[Corrective Recommendations]
    L --> M[Experiment Quality Report]
    M --> B
```

*This architecture represents the proposed initial prototype and will evolve during development.*


## Future Scope

SciVera aims to expand into:
- Chemistry – reaction and colour-change observations.
- Biology – microscopy and image-quality assessment.
- Environmental Science – environmental measurement validation.
- Other practical science activities.

## Development Status

**Current stage:** Initial concept and repository setup.

The working prototype and its capabilities will be developed during the hackathon.

---

*SciVera – Understand your experiment. Trust your measurements.*
