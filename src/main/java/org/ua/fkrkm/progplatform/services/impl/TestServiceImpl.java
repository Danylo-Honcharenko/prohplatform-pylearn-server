package org.ua.fkrkm.progplatform.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;
import org.ua.fkrkm.proglatformdao.dao.TestDaoI;
import org.ua.fkrkm.proglatformdao.dao.TestResultDaoI;
import org.ua.fkrkm.proglatformdao.entity.Question;
import org.ua.fkrkm.proglatformdao.entity.Test;
import org.ua.fkrkm.proglatformdao.entity.TestResult;
import org.ua.fkrkm.proglatformdao.entity.User;
import org.ua.fkrkm.progplatform.exceptions.ErrorConsts;
import org.ua.fkrkm.progplatform.exceptions.ProgPlatformNotFoundException;
import org.ua.fkrkm.progplatform.services.AuthUserServiceI;
import org.ua.fkrkm.progplatform.services.TestServiceI;
import org.ua.fkrkm.progplatformclientlib.data.TestData;
import org.ua.fkrkm.progplatformclientlib.request.*;
import org.ua.fkrkm.progplatformclientlib.response.*;
import com.google.gson.Gson;
import org.ua.fkrkm.progplatform.converters.AnswerDataToQuestionAnswerData;
import org.ua.fkrkm.progplatform.function.CheckAnswers;
import org.ua.fkrkm.progplatformclientlib.data.AnswerData;
import org.ua.fkrkm.progplatformclientlib.data.CheckTestAnswersResultData;
import org.ua.fkrkm.progplatformclientlib.data.QuestionAnswerData;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервіс для роботи з тестами
 */
@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestServiceI {

    // DAO для роботи з тестами
    private final TestDaoI testDao;
    // Конвертор
    private final Converter<CreateTestRequest, Test> createTestRequestTestConverter;
    // Конвертор
    private final Converter<Test, CreateTestResponse> createTestResponseTestConverter;
    // Конвертор
    private final Converter<Test, TestData> testTestDataConverter;
    // DAO для роботи з результатами тестування
    private final TestResultDaoI testResultDao;
    // Конвертор
    private final Converter<List<TestResult>, TestResultsResponse> testResultsResponseTestResultsConverter;
    // Сервіс для роботи с поточним користувачем в системі
    private final AuthUserServiceI authUserService;

    /**
     * {@inheritDoc}
     */
    @Override
    public CreateTestResponse create(CreateTestRequest request) {
        Test test = this.createTestRequestTestConverter.convert(request);
        long id = this.testDao.create(test);
        // Отримуємо збережений тест, щоб відповідь містила ID питань
        Test created = this.testDao.getById(id).stream()
                .findFirst()
                .orElseThrow(() -> new ProgPlatformNotFoundException(ErrorConsts.TEST_NOT_FOUND));
        return this.createTestResponseTestConverter.convert(created);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GetAllTestResponse getAll() {
        return new GetAllTestResponse(this.convertTests(this.testDao.getAll()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GetAllTestResponse getTestByTopicId(Long topicId) {
        return new GetAllTestResponse(this.convertTests(this.testDao.getByTopicId(topicId)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CheckTestAnswersResultResponse check(CheckTestAnswersRequest request) {
        // TODO: возможно заменить на авторизованого пользователя
        // Отримуємо тест по ID
        Test test = this.testDao.getById(request.getId()).stream()
                .findFirst()
                .orElseThrow(() -> new ProgPlatformNotFoundException(ErrorConsts.TEST_NOT_FOUND));
        // Отримуємо запитання та відповіді з бази
        List<Question> questions = test.getQuestions();
        // ID всіх питань
        List<Long> questionIds = questions.stream()
                .map(Question::getId)
                .toList();
        int maxAssessment = questions.size();
        // Зберігаємо правильні та неправильні відповіді
        Map<Boolean, List<AnswerData>> checkedAnswers = request.getAnswers()
                .stream()
                // Пропускаємо невідомі питання
                .filter((answerData) -> questionIds.contains(answerData.getQuestionId()))
                // Збираємо правильні та неправильні відповіді (true - правильні відповіді, false - неправильні)
                .collect(Collectors.partitioningBy(new CheckAnswers(questions)));
        // Отримуємо всі правильні відповіді
        List<AnswerData> correctAnswers = checkedAnswers.get(true);
        // Отримуємо кількість правильних відповідей
        int currentAssessment = correctAnswers.size();
        // Отримуємо всі неправильні відповіді
        List<QuestionAnswerData> wrongAnswers = checkedAnswers.get(false).stream()
                .map(new AnswerDataToQuestionAnswerData(questions))
                .toList();
        Date created = new Date();
        Gson gson = new Gson();
        // Зберігаємо результат тестування
        TestResult testResult = TestResult.builder()
                .userId(request.getUserId())
                .testId(request.getId())
                .maxAssessment(maxAssessment)
                .assessment(currentAssessment)
                .correct(gson.toJson(correctAnswers))
                .incorrect(gson.toJson(wrongAnswers))
                .created(created)
                .build();
        this.testResultDao.create(testResult);
        // Формуємо відповідь API
        return new CheckTestAnswersResultResponse(new CheckTestAnswersResultData(maxAssessment, currentAssessment, correctAnswers, wrongAnswers, created));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TestResultsResponse getAllUserTestResult() {
        User authUser = this.authUserService.getCurrentAuthUser();
        List<TestResult> results = this.testResultDao.getTestResultsByUserId(authUser.getId());
        return this.testResultsResponseTestResultsConverter.convert(results);
    }

    /**
     * Конвертація тестів у відображення
     *
     * @param tests тести
     * @return List<TestData> відображення тестів
     */
    private List<TestData> convertTests(List<Test> tests) {
        return tests.stream()
                .map(this.testTestDataConverter::convert)
                .toList();
    }
}
