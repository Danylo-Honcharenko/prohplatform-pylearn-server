package org.ua.fkrkm.progplatform.converters;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import org.ua.fkrkm.proglatformdao.entity.TestResult;
import org.ua.fkrkm.progplatformclientlib.data.AnswerData;
import org.ua.fkrkm.progplatformclientlib.data.CheckTestAnswersResultData;
import org.ua.fkrkm.progplatformclientlib.data.QuestionAnswerData;
import org.ua.fkrkm.progplatformclientlib.response.*;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@Component
public class TestResultListToTestResultsResponseResponse implements Converter<List<TestResult>, TestResultsResponse> {
    // Google Gson
    private final Gson gson = new Gson();

    @Override
    public TestResultsResponse convert(List<TestResult> source) {
        return new TestResultsResponse(convertListTestResultToListCheckTestAnswersResultData(source));
    }

    /**
     * Конвертор
     *
     * @param source вхідний список
     * @return List<CheckTestAnswersResultData> вихідний список
     */
    private List<CheckTestAnswersResultData> convertListTestResultToListCheckTestAnswersResultData(List<TestResult> source) {
        return source.stream()
                .map(this::convertTestResultToCheckTestAnswersResultData)
                .toList();
    }

    /**
     * Конвертор
     *
     * @param source вхідний об'єкт
     * @return CheckTestAnswersResultData вихідний об'єкт
     */
    private CheckTestAnswersResultData convertTestResultToCheckTestAnswersResultData(TestResult source) {
        return CheckTestAnswersResultData.builder()
                .currentAssessment(source.getAssessment())
                .maxAssessment(source.getMaxAssessment())
                .correctAnswers(this.convertStringToListAnswerData(source.getCorrect()))
                .wrongAnswers(this.convertStringToListQuestionAnswerData(source.getIncorrect()))
                .created(source.getCreated())
                .build();
    }

    /**
     * Конвертуємо строку у список об'єктів
     *
     * @param answer вхідна строка
     * @return List<AnswerData> список об'єктів
     */
    private List<AnswerData> convertStringToListAnswerData(String answer) {
        Type listOfMyClassObject = new TypeToken<ArrayList<AnswerData>>() {}.getType();
        return gson.fromJson(answer, listOfMyClassObject);
    }

    /**
     * Конвертуємо строку у список об'єктів
     *
     * @param question вхідна строка
     * @return List<QuestionAnswerData> список об'єктів
     */
    private List<QuestionAnswerData> convertStringToListQuestionAnswerData(String question) {
        Type listOfMyClassObject = new TypeToken<ArrayList<QuestionAnswerData>>() {}.getType();
        return gson.fromJson(question, listOfMyClassObject);
    }
}
