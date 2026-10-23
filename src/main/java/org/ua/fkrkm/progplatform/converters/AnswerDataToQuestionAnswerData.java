package org.ua.fkrkm.progplatform.converters;

import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.progplatformclientlib.data.AnswerData;
import org.ua.fkrkm.progplatformclientlib.data.QuestionAnswerData;

import java.util.List;
import java.util.function.Function;

/**
 * Конвертор відповіді у питання з правильною відповіддю
 */
public class AnswerDataToQuestionAnswerData implements Function<AnswerData, QuestionAnswerData> {

    // Список питань
    private final List<Question> questions;

    /**
     * Конструктор
     *
     * @param questions питання
     */
    public AnswerDataToQuestionAnswerData(List<Question> questions) {
        this.questions = questions;
    }

    @Override
    public QuestionAnswerData apply(AnswerData answerData) {
        for (Question question : questions) {
            if (question.getId().equals(answerData.getQuestionId())) {
                return QuestionAnswerData.builder()
                        .question(question.getQuestion())
                        .correctAnswer(question.getCorrectAnswer())
                        .options(question.getOptions())
                        .build();
            }
        }
        return QuestionAnswerData.builder().build();
    }
}
