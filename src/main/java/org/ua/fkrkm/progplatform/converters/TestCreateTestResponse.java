package org.ua.fkrkm.progplatform.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.proglatformdao.entity.Test;
import org.ua.fkrkm.progplatformclientlib.data.CreateTestData;
import org.ua.fkrkm.progplatformclientlib.data.QuestionData;
import org.ua.fkrkm.progplatformclientlib.response.*;

@Component
@RequiredArgsConstructor
public class TestCreateTestResponse implements Converter<Test, CreateTestResponse> {

    // Конвертор питань
    private final Converter<Question, QuestionData> questionConverter;

    @Override
    public CreateTestResponse convert(Test source) {
        return new CreateTestResponse(CreateTestData.builder()
                .id(source.getId())
                .name(source.getName())
                .topicId(source.getTopicId())
                .questions(source.getQuestions().stream()
                        .map(this.questionConverter::convert)
                        .toList())
                .created(source.getCreated())
                .build());
    }
}
