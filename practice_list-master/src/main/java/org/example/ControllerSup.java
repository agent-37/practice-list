package org.example;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@RestController
public class ControllerSup {
    private final DataSource dataSource;

    public ControllerSup(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Operation(summary = "Запрос на супервизоров по подстроке", description = """
            Запрос принимает произвольную строку и возвращает json со списком руководителей от вуза или организаций\n
            {\n
              "status": "success",\n
              "error": "none",\n
              "count_rows": 3,\n
              "rows": [\n
                {\n
                  "id": 78623415,\n
                  "name": "Мария Петрова",\n
                  "practice_type": "postgraduate",\n
                  "res": "prepare"\n
                },\n
                {\n
                  "id": 78623412,\n
                  "name": "Мария Петрова",\n
                  "practice_type": "industrial",\n
                  "res": "in_progress"\n
                },\n
                {\n
                  "id": 30,\n
                  "name": "Артем Григорьев",\n
                  "practice_type": "educational",\n
                  "res": "done"\n
                }\n
              ]\n
            }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetNameSup")
    public ResponseEntity GetNameSup(@RequestParam(required = false, defaultValue = "")  String ContextSup) {
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection())  {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select s.id, \n" +
                         "    s.name  \n" +
                         "from  uni.supervisor as s \n" +
                         "where LOWER(s.name) like('%" + ContextSup.toLowerCase() + "%')")) {
                //Запрос в БД
                ResultSetMetaData metaData = result.getMetaData();
                int columnCount = metaData.getColumnCount();
                while (result.next()) {
                    // Собираем каждую строку из ответа запроса
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = result.getObject(i);
                        row.put(columnName, value);
                    }
                    rows.add(row);
                }
                countRows = rows.size();
                Map<String, Object> successResponse = new LinkedHashMap<>();
                successResponse.put("status", "success");
                successResponse.put("error", "none");
                successResponse.put("count_rows", countRows);
                successResponse.put("rows", rows);
                return ResponseEntity.status(200).body(successResponse);
            } catch (SQLException e) {
                //Ошибка выполнения запроса
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Ошибка выполнения SQL-запроса");
                return ResponseEntity.status(500).body(queryErrorResponse) ;
            }
        } catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
