package org.ua.fkrkm.progplatform.converters;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.progplatformclientlib.data.QuestionData;

/**
 * Конвертер питання у відображення без правильної відповіді
 */
@Component
public class QuestionToQuestionData implements Converter<Question, QuestionData> {

    @Override
    public QuestionData convert(Question source) {
        return QuestionData.builder()
                .id(source.getId())
                .question(source.getQuestion())
                .options(source.getOptions())
                .build();
    }
}
