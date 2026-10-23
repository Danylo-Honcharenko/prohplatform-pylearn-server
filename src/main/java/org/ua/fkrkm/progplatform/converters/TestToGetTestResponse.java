package org.ua.fkrkm.progplatform.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.proglatformdao.entity.Test;
import org.ua.fkrkm.progplatformclientlib.data.GetTestData;
import org.ua.fkrkm.progplatformclientlib.data.QuestionData;
import org.ua.fkrkm.progplatformclientlib.response.*;

/**
 * Конвертер
 */
@Component
@RequiredArgsConstructor
public class TestToGetTestResponse implements Converter<Test, GetTestResponse> {

    // Конвертор питань
    private final Converter<Question, QuestionData> questionConverter;

    @Override
    public GetTestResponse convert(Test source) {
        return new GetTestResponse(GetTestData.builder()
                .name(source.getName())
                .questions(source.getQuestions().stream()
                        .map(questionConverter::convert)
                        .toList())
                .created(source.getCreated())
                .build());
    }
}
