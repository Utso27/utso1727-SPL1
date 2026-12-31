# Phase 1 console walkthrough

## Run in IntelliJ

Use JDK 25 and the project root as the working directory. Put the original semicolon-separated file at `data/students.csv`. Git ignores this file, so a fresh clone needs a local copy. Run `src/Main.java`. An optional first program argument overrides the path for Main. The dataset tests still expect the default location.

To see the error path, set the program argument to `missing.csv`. Expect an error with the absolute path and exit code 1. Clear the argument for the normal run. The program never writes to the dataset.

## Read Main from top to bottom

| Lines | What happens | Why |
| --- | --- | --- |
| 1–12 | Import project classes and Java library types. | The imports let us use short class names. They do not run training. |
| 14–16 | Define the class and two constants. | The ratio is applied within each class. Seed 42 repeats the shuffle given the same input order. |
| 18–19 | Java calls the static main method. The conditional operator picks the default file when no argument is supplied. | With no arguments, Java skips args[0], avoiding an invalid array access. |
| 20–25 | Read the complete file before calling run. Print expected input errors to the error stream and exit with code 1. | A failed read cannot pass a partial list to the trainer. Other programming errors still expose a stack trace. |
| 28–31 | Construct a splitter and obtain two lists. | The splitter groups by outcome, shuffles, rounds the training count per group, then shuffles the resulting partitions. There are 3,539 training and 885 test rows. |
| 32 | Print descriptive statistics. | Semester 2 summaries are historical. FeatureSelector excludes Semester 2 and the target from the model inputs. |
| 34 | Train using only the training list. | The method returns an object containing the fitted encoder, scaler and classifier. |
| 35–36 | Print the input and encoded dimensions. | One course field becomes 17 indicators, so 15 − 1 + 17 = 31. |
| 37 | Evaluate all test rows and print the resulting matrix and scores. | Rows are actual outcomes. Columns are predicted outcomes. |
| 38 | Print five example predictions. | These students already have known outcomes, so you can check the prediction. |

## Follow each change in Git

Open the Git log in IntelliJ and select the commit to compare before and after.

1. **15ce4cb — ConsoleBaselineTest.** A separate Java process runs Main. The test normalizes whitespace and checks the original loss, accuracy, matrix and macro F1. If you change report wording, review this output test separately from numerical tests.
2. **66477a3 — CSVReader and Main.** The old reader could skip malformed rows or return an empty list after an I/O failure. Reading now stops at the first invalid record. Blank lines are ignored. The reader checks the column count and final header field, so keep the original column order. It is a parser for this dataset, not a general CSV library. CSVReaderTest creates temporary fixtures and removes them after testing.
3. **6b58bfe — DataSplitter.** NaN passes ordinary less-than and greater-than checks because both comparisons are false. isFinite catches it. Rounding on tiny groups can leave one partition empty. The splitter rejects that before training. DataSplitterTest covers both cases.
4. **f30a672 — Outcome.** The enum assigns explicit integer codes to the CSV labels. Dropout is 0, Enrolled is 1 and Graduate is 2. The reader rejects an unknown target at its source line. The splitter uses the enum and encode builds an integer array in the same order as the feature rows.
5. **360a473 — EvaluationReport and PredictionReport.** Each matrix cell counts an actual/predicted pair. The diagonal contains correct predictions. Accuracy is (208 + 35 + 405) / 885. ModelEvaluator computes precision from columns and recall from rows. Dropout recall is 208 / 284. Macro F1 gives each class equal weight. The five examples have their own print loop.
6. **0bbe574 — StatisticsReport.** One distribution method prints all, training and testing counts. The original full-dataset feature preview and repeated debug printouts were removed. PreprocessingPipelineTest checks dimensions, encoding and scaling.
7. **9121d9e — TrainingPipeline and FittedPipeline.** Training selects raw features, learns course categories, encodes rows, learns numeric means and deviations, scales rows, then fits the classifier. The returned object keeps those three learned components together in memory. Both evaluation paths call transform. A single row is wrapped in a two-dimensional array because the encoder and scaler accept matrices. Index zero unwraps the result. LogisticRegression.mostLikelyClass validates the probabilities and keeps the first maximum on ties. The sample report reuses one probability vector. The softmax and gradient descent equations are unchanged.
8. **533027d — StandardScaler.** Course is at raw index 1. Every numeric column after it moves right by the number of additional course columns. Admission grade moves from index 4 to 20 with 17 courses and to 5 with two courses. Binary and course indicator values pass through. StandardScalerTest checks this with two synthetic rows and a constant age.
9. **9260a53 — FittedPipelineTest.** The batch path and the individual path each produce the expected 3 × 3 counts on the holdout. Matching totals alone would not prove student-by-student equality.

## Debug one record

Place a breakpoint at Main line 34 and step into train with F7. Inspect the first raw, encoded and scaled rows. Use F8 to step over the 500-epoch fit. Next put a breakpoint in FittedPipeline.probabilities. Inspect the three returned probabilities. Add them, pick the largest and use Outcome.fromCode to name it. In PredictionReport the real label is used for comparison only.

For the final demo explain why fitting the scaler on all 4,424 rows would let the test set influence training. Then show why the 12 and 64 in the Dropout row mean 76 missed cases. The 22.01% Enrolled recall remains a limitation.

## Boundaries

The current program retrains at startup and demonstrates historical records. A new unlabeled form, saved model, JavaFX interface and advisor warnings are separate work. An unseen course still raises an error because its indicator was never learned. The trained model should only accept courses it supports.
