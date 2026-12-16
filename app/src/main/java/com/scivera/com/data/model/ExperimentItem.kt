package com.scivera.com.data.model

data class ExperimentItem(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: String,
    val subject: ExperimentSubject,
    val aim: String,
    val equipmentList: List<String>,
    val steps: List<String>,
    val safetyNotes: String,
    val expectedObservations: String
)

object ExperimentDataSource {
    fun getExperimentsForSubject(subject: ExperimentSubject): List<ExperimentItem> {
        return when (subject) {
            ExperimentSubject.PHYSICS -> listOf(
                ExperimentItem(
                    id = "phys_motion",
                    title = "Phone Motion & Acceleration Analysis",
                    description = "Measure acceleration and rotation stability using device accelerometer and gyroscope during pendulum or free-fall motion.",
                    difficulty = "Intermediate",
                    subject = ExperimentSubject.PHYSICS,
                    aim = "To analyze linear acceleration and angular stability of a smartphone during controlled physical motion.",
                    equipmentList = listOf(
                        "Smartphone with SciVera installed",
                        "Secure mounting strap or padded test bench",
                        "Meter rule or pendulum string (1.0m)",
                        "Timing reference"
                    ),
                    steps = listOf(
                        "1. Securely mount or hold the smartphone firmly.",
                        "2. Open the SciVera Physics Motion experiment module.",
                        "3. Start live sensor collection and initiate the pendulum swing or controlled drop.",
                        "4. Record 3 consecutive trials of acceleration and angular velocity data.",
                        "5. Review motion stability and reliability assessment verdict."
                    ),
                    safetyNotes = "Ensure the smartphone is securely fastened to prevent drops or impact damage during motion trials.",
                    expectedObservations = "Stable harmonic acceleration curves with minimal random noise spikes when properly mounted."
                ),
                ExperimentItem(
                    id = "phys_pendulum",
                    title = "Simple Pendulum Period Measurement",
                    description = "Analyze swing periodicity and gravitational acceleration using manual timing and motion sensor validation.",
                    difficulty = "Beginner",
                    subject = ExperimentSubject.PHYSICS,
                    aim = "To determine the acceleration due to gravity (g) by measuring the period of a simple pendulum at various lengths.",
                    equipmentList = listOf(
                        "Smartphone accelerometer",
                        "Light inextensible string (100 cm)",
                        "Pendulum bob or secure anchor mass",
                        "Retort stand and clamp",
                        "Stopwatch"
                    ),
                    steps = listOf(
                        "1. Set up the pendulum with string length L = 1.0m.",
                        "2. Displace the bob by a small angle (< 10°) and release.",
                        "3. Record the time for 10 complete oscillations.",
                        "4. Repeat measurement 3 times to calculate average period T.",
                        "5. Compute gravitational acceleration g = 4π²L / T²."
                    ),
                    safetyNotes = "Ensure retort stand is weighted firmly so it does not topple during oscillation.",
                    expectedObservations = "Consistent periodic oscillation with stable frequency readings on the motion sensor."
                )
            )
            ExperimentSubject.CHEMISTRY -> listOf(
                ExperimentItem(
                    id = "chem_titration",
                    title = "Acid-Base Titration Variance Check",
                    description = "Perform repeated volumetric titration measurements and validate solution consistency against experimental error thresholds.",
                    difficulty = "Intermediate",
                    subject = ExperimentSubject.CHEMISTRY,
                    aim = "To determine the exact concentration of an unknown hydrochloric acid solution using standardized sodium hydroxide.",
                    equipmentList = listOf(
                        "Burette (50 mL)",
                        "Pipette (25 mL)",
                        "Conical flasks (250 mL)",
                        "Phenolphthalein indicator",
                        "Standard NaOH solution (0.1M)",
                        "HCl solution of unknown concentration"
                    ),
                    steps = listOf(
                        "1. Rinse and fill the burette with NaOH solution.",
                        "2. Pipette 25 mL of HCl into a clean conical flask.",
                        "3. Add 2 drops of phenolphthalein indicator.",
                        "4. Titrate until the first permanent pale pink endpoint is reached.",
                        "5. Record titration volume to ±0.05 mL and repeat for concordant results."
                    ),
                    safetyNotes = "Wear safety goggles and lab coat. Handle dilute acids and bases with care.",
                    expectedObservations = "Sharp color change from colorless to faint pink at the equivalence point."
                ),
                ExperimentItem(
                    id = "chem_temp",
                    title = "Exothermic Reaction Temperature Curve",
                    description = "Record temperature changes over time during neutralization and evaluate thermal stability.",
                    difficulty = "Beginner",
                    subject = ExperimentSubject.CHEMISTRY,
                    aim = "To measure temperature change during an acid-base neutralization reaction and determine enthalpy change.",
                    equipmentList = listOf(
                        "Polystyrene calorimeter cup",
                        "Digital thermometer or temperature probe",
                        "Measuring cylinders (50 mL)",
                        "1.0M Hydrochloric acid",
                        "1.0M Sodium hydroxide solution"
                    ),
                    steps = listOf(
                        "1. Measure 50 mL of HCl into the calorimeter and record initial temperature T1.",
                        "2. Add 50 mL of NaOH solution and stir gently with the thermometer.",
                        "3. Record maximum peak temperature reached T2.",
                        "4. Calculate temperature rise ΔT = T2 - T1.",
                        "5. Record manual measurement data in SciVera for reliability verification."
                    ),
                    safetyNotes = "Handle reactive solutions with caution; exothermic heat release may warm containers.",
                    expectedObservations = "Rapid temperature increase followed by gradual cooling curve stabilization."
                )
            )
            ExperimentSubject.BIOLOGY -> listOf(
                ExperimentItem(
                    id = "bio_specimen",
                    title = "Microscopic Specimen Observation",
                    description = "Document cellular specimen characteristics and capture setup photos with quantitative length and count records.",
                    difficulty = "Advanced",
                    subject = ExperimentSubject.BIOLOGY,
                    aim = "To observe plant cell structure under a light microscope and record quantitative dimension measurements.",
                    equipmentList = listOf(
                        "Compound light microscope",
                        "Allium (onion) scale leaf specimen",
                        "Glass microscope slides and cover slips",
                        "Iodine staining solution",
                        "Smartphone camera for documentation"
                    ),
                    steps = listOf(
                        "1. Prepare a thin epidermal peel of onion scale leaf on a glass slide.",
                        "2. Apply a drop of iodine stain and cover with a cover slip.",
                        "3. Focus under low power (10x) then high power (40x).",
                        "4. Capture a clear photo of cellular structure using SciVera setup camera.",
                        "5. Record average cell length measurements in micrometers."
                    ),
                    safetyNotes = "Exercise caution with glass slides and staining iodine.",
                    expectedObservations = "Clear rectangular plant cell walls, nuclei, and vacuole boundaries visible under high power."
                ),
                ExperimentItem(
                    id = "bio_transpiration",
                    title = "Plant Transpiration Rate Monitor",
                    description = "Measure water uptake over time and validate observational notes with structured numerical readings.",
                    difficulty = "Intermediate",
                    subject = ExperimentSubject.BIOLOGY,
                    aim = "To measure the rate of water uptake in a leafy shoot under varying environmental conditions using a potometer.",
                    equipmentList = listOf(
                        "Bubble potometer apparatus",
                        "Leafy shoot (e.g., celery or small plant cutting)",
                        "Vaseline/petroleum jelly for airtight seals",
                        "Ruler and stopwatch"
                    ),
                    steps = listOf(
                        "1. Assemble potometer underwater to ensure no air bubbles are trapped.",
                        "2. Insert leafy shoot securely and seal joints with petroleum jelly.",
                        "3. Introduce an air bubble into the capillary tube.",
                        "4. Measure distance moved by the air bubble every 3 minutes for 15 minutes.",
                        "5. Record readings and analyze water loss rate."
                    ),
                    safetyNotes = "Handle sharp plant stem cutting tools with care.",
                    expectedObservations = "Steady movement of the air bubble along the capillary tube reflecting water loss through leaves."
                )
            )
        }
    }
}
