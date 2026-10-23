package org.ua.fkrkm.progplatform.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.proglatformdao.entity.Test;
import org.ua.fkrkm.progplatformclientlib.data.QuestionData;
import org.ua.fkrkm.progplatformclientlib.data.TestData;

@Component
@RequiredArgsConstructor
public class TestToTestData implements Converter<Test, TestData> {

    // Конвертор питань
    private final Converter<Question, QuestionData> questionConverter;

    @Override
    public TestData convert(Test source) {
        return TestData.builder()
                .id(source.getId())
                .name(source.getName())
                .topicId(source.getTopicId())
                .questions(source.getQuestions().stream()
                        .map(questionConverter::convert)
                        .toList())
                .created(source.getCreated())
                .updated(source.getUpdated())
                .build();
    }
}
