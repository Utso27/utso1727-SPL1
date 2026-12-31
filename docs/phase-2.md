# Predicting a new student at the end of Semester 1

## Run it in IntelliJ

1. Open Main.java. Use JDK 25 and the project root as the working directory. The original dataset must be available locally at `data/students.csv`. It is excluded from Git.
2. Under Run > Edit Configurations, duplicate the Main application configuration. Name the copy Predict Student. Set Program arguments to `--predict` and keep Main as the main class. For a different file use `--predict "path/to/students.csv"`.
3. Run Predict Student. Training runs once on the seeded training split. After epoch 500, type one answer per prompt. Use a decimal point. Press Enter after each answer.
4. Answer y for another student or n to finish. Enter q at any prompt to cancel. The original Main configuration with empty arguments still runs the evaluation demo.

## Try a synthetic example

| Prompt in console order | Example | Interpretation |
| --- | ---: | --- |
| Application order | 1 | Integer from 0 to 9 |
| Course code | 9119 | Choose a code in the displayed list |
| Attendance | 1 | 1 daytime, 0 evening |
| Previous qualification grade | 142.5 | 0 to 200 |
| Admission grade | 151 | 0 to 200 |
| Debtor | 0 | 1 yes, 0 no |
| Tuition fees up to date | 1 | 1 yes, 0 no |
| Scholarship holder | 0 | 1 yes, 0 no |
| Age at enrollment | 20 | 1 to 120 |
| Enrolled units | 6 | Nonnegative integer |
| Credited units | 2 | At most enrolled |
| Evaluations | 8 | May exceed enrolled units |
| Approved units | 5 | At most enrolled |
| Semester grade | 13.5 | 0 to 20 |
| Units without evaluations | 1 | At most enrolled |

These bounds are application checks, not a guarantee that an input resembles the training population. For example, the original historical ages run from 17 to 70. Use only information known at the time of prediction. No name, ID, eventual outcome or second-semester grade is needed.

With the original file and seed 42 the example yields Dropout 16.07%, Enrolled 32.47% and Graduate 51.45%. The rounded display totals 99.99%. The program checks the unrounded sum. The largest value wins, even when it is below 50%. This is a model estimate, not an academic decision or a validated intervention threshold.

## Trace the code in commit order

1. **Semester1Input and FeatureSelector.** A Java record stores 15 named values. Java supplies accessors such as course(). No label exists in this type. Historical rows pass through fromStudent, which selects the same 15 fields. features() returns a fresh numerical array. Semester1InputTest checks the order against the original getters on every historical row.
2. **Input validation.** The compact record constructor runs before the fields are assigned. Throwing IllegalArgumentException stops invalid records from being constructed, even outside the console. The range helper rejects NaN and infinity explicitly. A future form can reuse this constructor. Course membership depends on training, so the encoder checks it separately.
3. **Prediction.** The constructor copies the probability array so the caller cannot change the result later. mostLikelyClass checks bounds and the sum, then chooses the first maximum. Outcome.fromCode translates the winning index. probability(category) uses the same index mapping to read a score.
4. **FittedPipeline.** predict wraps one feature vector in a one-row matrix for transform. The fitted encoder expands the course into indicator columns. The scaler applies the training means and deviations. Index zero extracts the only row for the existing Java predictProba method. No fit occurs here. supportedCourses exposes an immutable snapshot. FittedPipelineTest checks all three values on each of 885 historical test students against the existing probability method.
5. **PredictionReport.** printNew shows only the predicted class and distribution. printSamples also compares the prediction with a historical label. The shared formatter multiplies by 100 and rounds for display. PrintStream allows tests to capture text in memory.
6. **Main and PredictionConsole.** The --predict argument selects the interactive branch. Main splits before training, preserving the evaluation holdout. One fitted object lives across the whole loop. ask reads a complete line. integer and grade retry a single field. EndSession unwinds nested prompts on q or end of input. Enrollment is requested before credits for validation. The constructor restores the original feature order with credited at index 9 and enrolled at index 10.
7. **PredictionConsoleTest.** A Scanner reads scripted answers. An unknown course, blank answer, invalid attendance, NaN and too many approvals are corrected. The test compares two reports with one built directly from the named input. It also verifies that quitting midway produces no prediction.

## Debugging exercise

Break on the return statement of readStudent. Check that enrolled is 6 and credited is 2. Step into FittedPipeline.predict, then inspect the 15-element vector, the 31 transformed columns and the three softmax outputs. Compare Outcome.GRADUATE.code with the winning index. Explain why calling fit on this new student would change the meaning of the input.

Phase 2 keeps the fitted objects in memory. Closing and restarting trains again. Saving and loading the model is a separate step.
