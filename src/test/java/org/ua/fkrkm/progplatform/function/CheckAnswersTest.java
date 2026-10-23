package org.ua.fkrkm.progplatform.function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.progplatformclientlib.data.AnswerData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckAnswersTest {

    private CheckAnswers checkAnswers;

    @BeforeEach
    public void setUp() {
        Question question = Question.builder()
                .id(1L)
                .question("Question")
                .correctAnswer("A")
                .options(List.of("A", "B"))
                .build();
        this.checkAnswers = new CheckAnswers(List.of(question));
    }

    @Test
    public void correctAnswerTest() {
        assertTrue(checkAnswers.test(new AnswerData(1L, "A")));
    }

    @Test
    public void wrongAnswerTest() {
        assertFalse(checkAnswers.test(new AnswerData(1L, "B")));
    }

    @Test
    public void unknownQuestionTest() {
        assertFalse(checkAnswers.test(new AnswerData(2L, "A")));
    }
}
