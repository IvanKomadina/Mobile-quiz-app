# Mobile Quiz App
 
The app allows users to play a timed geography quiz and track their results using Firebase.

---

## ✨ Features

- User authentication (Register / Login) using Firebase Authentication
- Timed quiz with countdown timer
- Random selection of 10 questions from a larger question pool
- Score system with penalties for incorrect answers
- Celebration screen for successful quiz results
- Saving quiz results (score + time taken) to Firebase Firestore
- Personal results view (My Results)
- State handling during interruptions (e.g. phone calls)

---

## 🧠 Quiz Rules

- The quiz consists of **10 randomly selected geography questions**
- Each correct answer increases the score
- Each incorrect answer decreases the score (minimum score is 0)
- The timer counts down during the quiz
- The quiz ends when:
  - all questions are answered, or
  - the timer reaches 0
- Celebration screen is shown if the player achieves **5 or more correct answers**

---

## 🛠️ Technologies Used

- **Android (Kotlin)**
- **Firebase Authentication** – user login and registration
- **Firebase Firestore** – storing questions and quiz results

---

## 📂 Firebase Structure

### `questions` collection
```json
{
  "questionText": "Which country has the longest coastline in the world?",
  "options": ["Russia", "Canada", "Indonesia", "Australia"],
  "correctAnswerIndex": 1
}
