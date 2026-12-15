package com.miashs.fluentlyenglish.utils;

import com.miashs.fluentlyenglish.dao.QuestionDao;
import com.miashs.fluentlyenglish.models.Question;

public class QuestionSeeder {

    // runs only when the table is empty, so questions are never duplicated
    public static void seedIfEmpty(QuestionDao dao) {
        if (dao.getQuestionCount() > 0) return;

        // --- 1. GRAMMAR EXERCISES (قسم القواعد) ---
        dao.insertQuestion(new Question("A1", "grammar", "She ___ at a hospital every day.",
                "works", "work", "working", "worked", 1, "Present Simple: He/She/It takes verb + -s (works)."));
        dao.insertQuestion(new Question("A2", "grammar", "We ___ to London two years ago.",
                "visited", "visit", "visiting", "have visited", 1, "Past Simple: Completed action in the past ('two years ago') uses visited."));
        dao.insertQuestion(new Question("B1", "grammar", "I ___ this car for five years.",
                "have had", "have", "had", "am having", 1, "Present Perfect: Action starting in the past and continuing to present uses have + V3."));
        dao.insertQuestion(new Question("B1", "grammar", "If it rains tomorrow, we ___ at home.",
                "will stay", "stayed", "would stay", "stay", 1, "First Conditional: If + Present Simple, Will + Verb."));
        dao.insertQuestion(new Question("B2", "grammar", "The letter ___ sent by the secretary yesterday.",
                "was", "is", "were", "has been", 1, "Past Passive: Subject + was/were + Past Participle (was sent)."));

        // --- 2. GENERAL KNOWLEDGE / CULTURE (قسم الثقافة العامة بالإنجليزية) ---
        dao.insertQuestion(new Question("A2", "culture", "What is the capital city of Australia?",
                "Canberra", "Sydney", "Melbourne", "Brisbane", 1, "Canberra is the official capital city of Australia (not Sydney)."));
        dao.insertQuestion(new Question("A2", "culture", "Which planet is known as the 'Red Planet'?",
                "Mars", "Venus", "Jupiter", "Saturn", 1, "Mars is called the Red Planet because of iron oxide on its surface."));
        dao.insertQuestion(new Question("B1", "culture", "Who wrote the famous play 'Romeo and Juliet'?",
                "William Shakespeare", "Charles Dickens", "Mark Twain", "Ernest Hemingway", 1, "William Shakespeare wrote Romeo and Juliet in the late 16th century."));
        dao.insertQuestion(new Question("B1", "culture", "What is the largest ocean on Earth?",
                "Pacific Ocean", "Atlantic Ocean", "Indian Ocean", "Arctic Ocean", 1, "The Pacific Ocean is the largest and deepest ocean on Earth."));
        dao.insertQuestion(new Question("B2", "culture", "Which gas do plants absorb during photosynthesis?",
                "Carbon Dioxide", "Oxygen", "Nitrogen", "Hydrogen", 1, "Plants absorb Carbon Dioxide (CO2) and release Oxygen."));

        // --- 3. VOCABULARY & IDIOMS (قسم المفردات والمصطلحات) ---
        dao.insertQuestion(new Question("A1", "vocabulary", "What is the opposite of 'generous'?",
                "stingy", "kind", "polite", "honest", 1, "'Stingy' (بخيل) is the opposite of 'generous' (كريم)."));
        dao.insertQuestion(new Question("B1", "vocabulary", "What does the idiom 'break the ice' mean?",
                "To make people feel more comfortable", "To freeze water", "To break something fragile", "To get angry", 1, "'Break the ice' means to relieve tension and make social conversation easier."));
        dao.insertQuestion(new Question("B2", "vocabulary", "Which word means 'unwilling to do something'?",
                "Reluctant", "Eager", "Delighted", "Confident", 1, "'Reluctant' means hesitant or unwilling (غير راغب / متردد)."));
        dao.insertQuestion(new Question("A2", "vocabulary", "A person who designs buildings is called an ___.",
                "architect", "engineer", "artist", "author", 1, "An architect (مهندس معماري) designs buildings."));
        dao.insertQuestion(new Question("B1", "vocabulary", "What is a synonym for 'essential'?",
                "crucial", "optional", "minor", "extra", 1, "'Crucial' and 'essential' both mean extremely important or necessary."));

        // --- 4. SYNTAX & PREPOSITIONS (قسم النحو وتركيب الجمل وحروف الجر) ---
        dao.insertQuestion(new Question("A1", "syntax", "She has been living in Paris ___ 2018.",
                "since", "for", "in", "from", 1, "Use 'since' with a specific starting time point (since 2018)."));
        dao.insertQuestion(new Question("A2", "syntax", "He is very interested ___ learning new languages.",
                "in", "at", "on", "about", 1, "The adjective 'interested' is always followed by the preposition 'in'."));
        dao.insertQuestion(new Question("B1", "syntax", "I am looking forward ___ meeting you next week.",
                "to", "for", "at", "with", 1, "The phrase 'look forward to' is followed by 'to' + V-ing/Noun."));
        dao.insertQuestion(new Question("A1", "syntax", "___ apple a day keeps the doctor away.",
                "An", "A", "The", "Some", 1, "Use 'An' before words starting with a vowel sound ('apple')."));
        dao.insertQuestion(new Question("B1", "syntax", "He didn't attend the meeting ___ he was sick.",
                "because", "despite", "although", "so", 1, "Use 'because' to introduce a reason or cause."));
    }
}
