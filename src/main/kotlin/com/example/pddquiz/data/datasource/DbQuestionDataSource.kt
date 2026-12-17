package com.example.pddquiz.data.datasource

import com.example.pddquiz.db.DatabaseManager
import com.example.pddquiz.model.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.ResultSet

class DbQuestionDataSource(
    private val databaseManager: DatabaseManager
) {
    suspend fun fetchQuestions(): List<Question> = fetchQuestionsByCategory(null)

    suspend fun fetchQuestionsByCategory(category: String?): List<Question> =
        withContext(Dispatchers.IO) {
            val ids = fetchRandomQuestionIds(category)
            if (ids.isEmpty()) {
                println("Вопросы не найдены")
                emptyList()
            } else {
                fetchQuestions(ids)
            }
        }

    /**
     * Выбирает до 10 случайных вопросов, у которых ровно 4 варианта ответа.
     */
    private fun fetchRandomQuestionIds(category: String?): List<Long> {
        val categoryClause = if (category != null) "AND q2.ticket_category = ? " else ""
        val query = """
            SELECT q2.id
            FROM pdd_question q2
            WHERE EXISTS (
                SELECT 1 FROM pdd_answer_option ao2
                WHERE ao2.question_id = q2.id
                GROUP BY ao2.question_id
                HAVING COUNT(*) = 4
            )
            $categoryClause
            ORDER BY RANDOM()
            LIMIT 10
        """.trimIndent()

        val ids = mutableListOf<Long>()
        databaseManager.createConnection().use { connection ->
            connection.prepareStatement(query).use { ps ->
                if (category != null) {
                    ps.setString(1, category)
                }
                ps.executeQuery().use { resultSet ->
                    while (resultSet.next()) {
                        ids.add(resultSet.getLong("id"))
                    }
                }
            }
        }
        return ids
    }

    /**
     * Загружает вопросы и все их варианты одним JOIN-запросом
     * (вместо отдельного запроса на каждый вопрос).
     */
    private fun fetchQuestions(ids: List<Long>): List<Question> {
        val placeholders = ids.joinToString(",") { "?" }
        val query = """
            SELECT q.id, q.title, q.question_text, q.ticket_number, q.ticket_category,
                   q.correct_answer, q.answer_tip, q.image_data, q.image_media_type,
                   ao.answer_text, ao.option_index, ao.is_correct
            FROM pdd_question q
            JOIN pdd_answer_option ao ON ao.question_id = q.id
            WHERE q.id IN ($placeholders)
            ORDER BY q.id, ao.option_index
        """.trimIndent()

        val rows = LinkedHashMap<Long, QuestionRow>()
        databaseManager.createConnection().use { connection ->
            connection.prepareStatement(query).use { ps ->
                ids.forEachIndexed { index, id ->
                    ps.setLong(index + 1, id)
                }
                ps.executeQuery().use { resultSet ->
                    while (resultSet.next()) {
                        val questionId = resultSet.getLong("id")
                        val row = rows.getOrPut(questionId) {
                            QuestionRow(
                                title = resultSet.safeGetString("title"),
                                text = resultSet.safeGetString("question_text") ?: "Без текста вопроса",
                                ticketNumber = resultSet.safeGetInt("ticket_number"),
                                ticketCategory = resultSet.safeGetString("ticket_category"),
                                hasCorrectAnswer = resultSet.safeGetString("correct_answer") != null,
                                explanation = resultSet.safeGetString("answer_tip"),
                                image = resultSet.safeGetImageBase64("image_data"),
                                imageMediaType = resultSet.safeGetString("image_media_type")
                            )
                        }
                        row.options.add(resultSet.getString("answer_text") ?: "")
                        if (resultSet.getBoolean("is_correct")) {
                            row.correctOptionIndex = row.options.size - 1
                        }
                    }
                }
            }
        }

        // Сохраняем случайный порядок, полученный из fetchRandomQuestionIds
        return ids.mapNotNull { id ->
            val row = rows[id] ?: return@mapNotNull null
            if (!row.hasCorrectAnswer) {
                println("Пропуск вопроса id=$id: нет correct_answer")
                return@mapNotNull null
            }
            if (row.options.size < 2) {
                println("Пропуск вопроса id=$id: менее 2 вариантов ответа")
                return@mapNotNull null
            }
            Question(
                id = id,
                title = row.title,
                text = row.text,
                ticketNumber = row.ticketNumber,
                ticketCategory = row.ticketCategory,
                options = row.options,
                correctAnswer = row.correctOptionIndex,
                explanation = row.explanation,
                image = row.image,
                imageMediaType = row.imageMediaType
            )
        }
    }

    /** Промежуточное накопление полей вопроса во время обхода JOIN-результата. */
    private class QuestionRow(
        val title: String?,
        val text: String,
        val ticketNumber: Int?,
        val ticketCategory: String?,
        val hasCorrectAnswer: Boolean,
        val explanation: String?,
        val image: String?,
        val imageMediaType: String?
    ) {
        val options = mutableListOf<String>()
        var correctOptionIndex = 0
    }

    private fun ResultSet.safeGetString(columnLabel: String): String? =
        getString(columnLabel).takeIf { it != null && it.isNotEmpty() }

    private fun ResultSet.safeGetInt(columnLabel: String): Int? =
        getInt(columnLabel).takeIf { !wasNull() }

    @OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)
    private fun ResultSet.safeGetImageBase64(columnLabel: String): String? =
        getBytes(columnLabel)?.let { kotlin.io.encoding.Base64.Default.encode(it) }
}
