# Quiz Leaderboard System — Internship Assignment

## Problem Overview

This project simulates a real-world backend integration scenario.
The application consumes quiz data from an external API (validator), processes it correctly, and generates a final leaderboard.

Due to distributed system behavior, duplicate API responses may occur across multiple calls.
The system must handle these duplicates properly to ensure accurate results.

---

## Objective

* Poll the API 10 times
* Collect all quiz events
* Remove duplicate entries using (roundId + participant)
* Aggregate total scores per participant
* Generate a sorted leaderboard
* Compute total score across all users
* Submit the final result

---

## Approach

### 1. API Polling

* Called API endpoint `/quiz/messages`
* Used `poll=0` to `poll=9`
* Maintained delay between requests
* Implemented retry mechanism for server failures

---

### 2. Handling Failures

* API may return:

  * "no available server"
* Implemented retry logic until valid JSON is received
* Ensured all 10 polls are completed successfully

---

### 3. Deduplication Logic

* Used a HashSet to track processed events
* Unique key:

```
roundId + "_" + participant
```

* Prevents duplicate score addition

---

### 4. Score Aggregation

* Used HashMap<String, Integer>
* Key → participant name
* Value → total score

---

### 5. Leaderboard Generation

* Converted map to list
* Sorted in descending order of scores

---

### 6. Submission

* Built JSON request in required format:

```json
{
  "regNo": "RA2311003010816",
  "leaderboard": [
    { "participant": "Alice", "totalScore": 280 },
    { "participant": "Bob", "totalScore": 295 },
    { "participant": "Charlie", "totalScore": 260 }
  ]
}
```

* Sent POST request to `/quiz/submit`

---

## Sample Output

```
Total Score: 835
FINAL RESPONSE: {"isCorrect": true, "isIdempotent": true, "message": "Correct!"}
```

---

## Key Concepts Used

* REST API Integration
* JSON Parsing (Gson)
* HashSet for deduplication
* HashMap for aggregation
* Sorting collections
* Retry handling for unreliable APIs

---

## How to Run

1. Clone the repository:

```
git clone https://github.com/cindrelaa/quiz-bajaj
```

2. Open project in IntelliJ 

3. Update your register number in:

```java
static String REG_NO = "YOUR_REG_NO";
```

4. Run Main.java

5. Wait for execution due to API delays

---


```

---

## Project Structure

```
src/
 └── main/java/org/example/
      ├── Main.java
      ├── Event.java
      └── ApiResponse.java
```

---

## Conclusion

This project demonstrates handling real-world backend challenges such as:

* Duplicate data handling
* API unreliability
* Data aggregation
* Leaderboard generation

