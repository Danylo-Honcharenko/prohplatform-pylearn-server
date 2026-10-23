package org.ua.fkrkm.progplatform.converters;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.proglatformdao.entity.Test;
import org.ua.fkrkm.progplatformclientlib.request.*;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class CreateTestRequestToTest implements Converter<CreateTestRequest, Test> {

    @Override
    public Test convert(CreateTestRequest source) {
        return Test.builder()
                .name(source.getName())
                .topicId(source.getTopicId())
                .questions(convertQuestions(source.getQuestions()))
                .created(new Date())
                .build();
    }

    /**
     * Конвертація питань запиту у питання тесту
     *
     * @param questions питання запиту
     * @return List<Question> питання тесту
     */
    private List<Question> convertQuestions(List<QuestionRequest> questions) {
        if (Objects.isNull(questions)) return Collections.emptyList();

        return questions.stream()
                .map(this::convertQuestion)
                .toList();
    }

    /**
     * Конвертація питання запиту у питання тесту
     *
     * @param question питання запиту
     * @return Question питання тесту
     */
    private Question convertQuestion(QuestionRequest question) {
        return Question.builder()
                .question(question.getQuestion())
                .correctAnswer(question.getCorrectAnswer())
                .options(question.getOptions())
                .build();
    }
}
