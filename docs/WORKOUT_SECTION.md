# Workout Section Documentation (Updated)

The Workout section of Stella is designed for efficient, high-performance tracking of gym sessions and body weight progress.

## Recent Fixes & Improvements

### 1. Enhanced Recording Flow
- **Step 1 (Muscle Selection)**:
    - **2x4 Grid**: Muscle groups are now organized in a clear, large-button grid for easier selection on the move.
    - **Adaptive Layout**: Buttons expand to fill available vertical and horizontal space.
    - **New Groups**: Added "Abs" and "Cardio" with custom icons.
- **Step 2 (Weight Entry)**:
    - **Smart Defaults**: Automatically pulls the last recorded body weight.
    - **Persistent Saving**: Clicking "Next" now immediately saves the daily weight record.
- **Step 3 (Exercises)**:
    - **Autosave**: Every interaction (adding exercise, updating sets, changing reps) is automatically saved to the database to prevent data loss.
    - **Rep Controls**: Added `+` and `-` buttons for quick adjustments. Default reps set to 10.
    - **Decimal Precision**: Fixed a bug where entering decimal points in weights would cause UI glitches.

### 2. Advanced Visualizations
- **Weight Progress Graph**:
    - **Smooth Curve**: Uses cubic bezier interpolation for a high-quality "smooth" look.
    - **Unique Dates**: Ensured only one record per day is plotted to avoid overlapping labels.
    - **Bottom Stats**: Displays "Lightest" and "Heaviest" weights for quick motivation.
- **Workout Calendar**:
    - **Interactive Details**: Clicking any date on the calendar now displays the specific exercises and sets performed that day directly on the dashboard.

## Data Schema (Room)
- `WorkoutSession`: High-level session info (date, body weight, muscle groups).
- `WorkoutExercise`: Exercises linked to a session via `sessionId`.
- `WorkoutSet`: Sets linked to an exercise via `exerciseId`.
- `WeightRecord`: Daily body weight logs (unique per date).
