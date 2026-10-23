package org.ua.fkrkm.progplatform.function;

import org.springframework.util.Assert;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.progplatformclientlib.data.AnswerData;

import java.util.List;
import java.util.function.Predicate;

/**
 * Клас перевірки відповідей
 */
public class CheckAnswers implements Predicate<AnswerData> {
    // Список питань
    private final List<Question> questions;

    /**
     * Конструктор
     *
     * @param questions питання
     */
    public CheckAnswers(List<Question> questions) {
        this.questions = questions;
    }

    @Override
    public boolean test(AnswerData answerData) {
        Assert.notNull(answerData,
                "AnswerData must not be null!");
        for (Question question : questions) {
            if (question.getId().equals(answerData.getQuestionId())) {
                return question.getCorrectAnswer().equals(answerData.getAnswer());
            }
        }
        return false;
    }
}
